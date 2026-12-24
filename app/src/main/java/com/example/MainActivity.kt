package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GridleRepository
import com.example.data.PuzzleCatalog
import com.example.data.local.GridleDatabase
import com.example.data.online.OnlineRepository
import com.example.ui.ActiveScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.ArchiveScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.PlayerNameScreen
import com.example.ui.screens.onGoogleSignInClicked
import com.example.ui.screens.signOutFromFirebase
import com.example.ui.theme.GridleTheme
import com.example.ui.theme.LocalGridleColors
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.game.WordleDictionary.ensureLoaded(applicationContext)
        enableEdgeToEdge()
        setContent {
            GridleAppRoot()
        }
    }
}

@Composable
private fun GridleAppRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var playAsAnonymous by remember { mutableStateOf(false) }

    val user = currentUser
    LaunchedEffect(user != null) {
        if (user != null) playAsAnonymous = false
    }
    when {
        user != null -> {
            key(user.uid) {
                GridleSessionApp(
                    currentUserId = user.uid,
                    googleDisplayName = user.displayName.orEmpty(),
                    isAnonymous = false
                )
            }
        }

        playAsAnonymous -> {
            key("anonymous") {
                GridleSessionApp(
                    currentUserId = "",
                    googleDisplayName = "",
                    isAnonymous = true
                )
            }
        }

        else -> {
            GridleTheme(darkTheme = false) {
                AuthScreen(
                    onAuthSuccess = { playAsAnonymous = false },
                    onPlayAnonymous = { playAsAnonymous = true }
                )
            }
        }
    }
}

@Composable
private fun GridleSessionApp(
    currentUserId: String,
    googleDisplayName: String,
    isAnonymous: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val sessionKey = if (isAnonymous) "anonymous" else currentUserId
    val viewModel: GameViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = GridleDatabase.getInstance(app)
                val localRepo = GridleRepository(db.gridleDao())
                val onlineRepo = if (isAnonymous) {
                    null
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    OnlineRepository(FirebaseFirestore.getInstance(databaseId))
                }
                val wordlePrefs = app.getSharedPreferences("gridle_wordle_state", Context.MODE_PRIVATE)
                GameViewModel(
                    repository = localRepo,
                    onlineRepository = onlineRepo,
                    currentUserId = currentUserId,
                    googleDisplayName = googleDisplayName,
                    isAnonymous = isAnonymous,
                    wordlePrefs = wordlePrefs
                )
            }
        }
    )

    val launchGoogleSignIn: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { },
            onAuthError = { msg -> viewModel.showToast(msg, isWarning = true) },
            scope = scope
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.setAppForeground(true)
                Lifecycle.Event.ON_STOP -> viewModel.setAppForeground(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val feedState by viewModel.feedState.collectAsStateWithLifecycle()

    GridleTheme(darkTheme = state.prefs.darkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = LocalGridleColors.current.canvas
        ) {
            when {
                !state.isLoaded || !state.isProfileLoaded -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = LocalGridleColors.current.wordleGreen)
                    }
                }

                state.needsPlayerName -> {
                    PlayerNameScreen(
                        suggestedName = state.suggestedName,
                        isSaving = state.isSavingName,
                        errorMessage = state.nameError,
                        onSaveName = viewModel::savePlayerName
                    )
                }

                else -> {
                    Crossfade(
                        targetState = state.currentScreen,
                        animationSpec = tween(durationMillis = 220),
                        label = "screenCrossfade"
                    ) { screen ->
                        when (screen) {
                            ActiveScreen.GAME -> GameScreen(
                                state = state,
                                onCellTap = viewModel::selectCell,
                                onToggleDirection = viewModel::toggleDirection,
                                onSelectClue = viewModel::selectClue,
                                onPrevClue = { viewModel.moveToAdjacentClue(-1) },
                                onNextClue = { viewModel.moveToAdjacentClue(1) },
                                onKeyTap = viewModel::onKeyTap,
                                onBackspace = viewModel::onBackspace,
                                onCheckWord = viewModel::onCheckWord,
                                onRequestGiveUp = { viewModel.setGiveUpDialogVisible(true) },
                                onConfirmGiveUp = viewModel::confirmGiveUp,
                                onCancelGiveUp = { viewModel.setGiveUpDialogVisible(false) },
                                onOpenArchive = viewModel::navigateToArchive,
                                onOpenFeed = viewModel::navigateToFeed,
                                onOpenStats = { viewModel.setStatsDialogVisible(true) },
                                onCloseStats = { viewModel.setStatsDialogVisible(false) },
                                onCloseTutorial = viewModel::dismissTutorial,
                                onOpenSettings = { viewModel.setSettingsDialogVisible(true) },
                                onCloseSettings = { viewModel.setSettingsDialogVisible(false) },
                                onOpenChangeName = { viewModel.setChangeNameDialogVisible(true) },
                                onCloseChangeName = { viewModel.setChangeNameDialogVisible(false) },
                                onSavePlayerName = viewModel::savePlayerName,
                                onOpenAllClues = { viewModel.setAllCluesSheetVisible(true) },
                                onCloseAllClues = { viewModel.setAllCluesSheetVisible(false) },
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onToggleZenMode = viewModel::toggleZenMode,
                                onToggleHaptics = viewModel::toggleHaptics,
                                onResetPuzzle = viewModel::resetCurrentPuzzle,
                                onNextPuzzle = viewModel::openNextPuzzle,
                                onReviewBoard = { viewModel.setResultDialogVisible(false) },
                                onReopenResult = { viewModel.setResultDialogVisible(true) },
                                onRetryPost = viewModel::retryPostCurrentResult,
                                onSignIn = launchGoogleSignIn,
                                onSignOut = { signOutFromFirebase(credentialManager, scope) },
                                onClearToast = viewModel::clearToast,
                                buildShareText = viewModel::buildShareText,
                                onWordleKeyTap = viewModel::onWordleKeyTap,
                                onWordleBackspace = viewModel::onWordleBackspace,
                                onWordleSubmit = viewModel::onWordleSubmit,
                                onProceedToCrossword = viewModel::proceedToCrossword,
                                onRetryWordle = viewModel::retryWordle,
                                onOpenWordleRecap = { viewModel.setWordleRecapVisible(true) },
                                onCloseWordleRecap = { viewModel.setWordleRecapVisible(false) },
                                onOpenClueWordle = viewModel::openClueWordle,
                                onCloseClueWordle = viewModel::closeClueWordle,
                                onFinishPenguinAnimation = viewModel::finishPenguinAnimation,
                                onReplayPenguinAnimation = viewModel::replayPenguinAnimation
                            )

                            ActiveScreen.ARCHIVE -> ArchiveScreen(
                                puzzles = PuzzleCatalog.puzzles,
                                currentPuzzleId = state.puzzle.id,
                                progressMap = state.allProgress,
                                onSelectPuzzle = viewModel::openPuzzle,
                                onBack = viewModel::navigateToGame
                            )

                            ActiveScreen.FEED -> FeedScreen(
                                feedState = feedState,
                                currentUserId = currentUserId,
                                currentPuzzleId = state.puzzle.id,
                                onDeleteMyResult = viewModel::deleteOnlineResult,
                                onSignInClick = launchGoogleSignIn,
                                onBack = viewModel::navigateToGame
                            )
                        }
                    }
                }
            }
        }
    }
}
