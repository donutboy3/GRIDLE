package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PuzzleStatus
import com.example.ui.GameUiState
import com.example.ui.components.AllCluesBottomSheet
import com.example.ui.components.ChangeNameDialog
import com.example.ui.components.ClueBar
import com.example.ui.components.ClueListItemRow
import com.example.ui.components.CrosswordGrid
import com.example.ui.components.GameKeyboard
import com.example.ui.components.GiveUpConfirmDialog
import com.example.ui.components.HowToPlayDialog
import com.example.ui.components.GriddleMascotLineup
import com.example.ui.components.GriddleMascotOverlay
import com.example.ui.components.ResultDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.StatsDialog
import com.example.ui.components.WordleGateView
import com.example.ui.components.WordleRecapDialog
import com.example.ui.components.formatTimer
import com.example.ui.theme.LocalGridleColors
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    state: GameUiState,
    onCellTap: (com.example.data.model.CellKey) -> Unit,
    onToggleDirection: () -> Unit,
    onSelectClue: (com.example.data.model.PuzzleClue) -> Unit,
    onPrevClue: () -> Unit,
    onNextClue: () -> Unit,
    onKeyTap: (Char) -> Unit,
    onBackspace: () -> Unit,
    onCheckWord: () -> Boolean,
    onRequestGiveUp: () -> Unit,
    onConfirmGiveUp: () -> Unit,
    onCancelGiveUp: () -> Unit,
    onOpenArchive: () -> Unit,
    onOpenFeed: () -> Unit,
    onOpenStats: () -> Unit,
    onCloseStats: () -> Unit,
    onCloseTutorial: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onOpenChangeName: () -> Unit,
    onCloseChangeName: () -> Unit,
    onSavePlayerName: (String) -> Unit,
    onOpenAllClues: () -> Unit,
    onCloseAllClues: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onToggleZenMode: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResetPuzzle: () -> Unit,
    onNextPuzzle: () -> Unit,
    onReviewBoard: () -> Unit,
    onReopenResult: () -> Unit,
    onRetryPost: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onClearToast: () -> Unit,
    buildShareText: () -> String,
    onWordleKeyTap: (Char) -> Unit = {},
    onWordleBackspace: () -> Unit = {},
    onWordleSubmit: () -> Boolean = { false },
    onProceedToCrossword: () -> Unit = {},
    onRetryWordle: () -> Unit = {},
    onOpenWordleRecap: () -> Unit = {},
    onCloseWordleRecap: () -> Unit = {},
    onOpenClueWordle: (String) -> Unit = {},
    onCloseClueWordle: () -> Unit = {},
    onFinishPenguinAnimation: () -> Unit = {},
    onReplayPenguinAnimation: () -> Unit = {}
) {
    val gridleColors = LocalGridleColors.current
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    fun shareResult() {
        val score = com.example.game.GridleScorer.calculateForPuzzle(
            puzzle = state.puzzle,
            status = state.status,
            elapsedSeconds = state.elapsedSeconds,
            checksUsed = state.checksUsed,
            solvedCells = state.lastResultSolvedCells,
            isZen = state.isZenSession,
            streak = state.stats.currentStreak,
            clueTimings = state.clueSolveTimings,
            wordlesUsed = state.unlockedWordleCount
        ).totalScore
        val text = "#${state.puzzle.id}\n$score pts"
        val activeMascot = GriddleMascotLineup.rotated(state.puzzle.id + state.penguinAnimationSeq)
        val imageUri = com.example.game.ShareCardGenerator.createShareImageUri(
            context = context,
            puzzle = state.puzzle,
            status = state.status,
            lockedCells = state.lockedCells,
            totalScore = score,
            mascot = activeMascot
        )
        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        if (imageUri != null) {
            val clip = android.content.ClipData.newUri(context.contentResolver, "Gridle", imageUri)
            clipboard.setPrimaryClip(clip)
            android.widget.Toast.makeText(
                context,
                "Screenshot copied! Paste in text or email",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        } else {
            val clip = android.content.ClipData.newPlainText("Gridle", text)
            clipboard.setPrimaryClip(clip)
            android.widget.Toast.makeText(
                context,
                "Score copied! Paste in text or email",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(state.toastEvent?.id) {
        if (state.toastEvent != null) {
            delay(1900L)
            onClearToast()
        }
    }

    val activeClue = state.activeClue
    val activeWordSolved = activeClue != null && activeClue.cells.all { it in state.lockedCells }
    val activeWordComplete = activeClue != null && activeClue.cells.all {
        it in state.lockedCells || state.gridLetters[it] != null
    }

    Scaffold(
        containerColor = gridleColors.canvas,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Broadsheet Masthead TopBar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenArchive,
                        modifier = Modifier.testTag("top_archive_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GridView,
                            contentDescription = stringResource(R.string.cd_archive),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onOpenFeed,
                        modifier = Modifier.testTag("top_feed_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Public,
                            contentDescription = stringResource(R.string.cd_feed),
                            tint = gridleColors.wordleGreen
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = {
                                if (state.isAnonymous) onOpenSettings() else onOpenChangeName()
                            }),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "${state.playerName.ifBlank { "Player" }} · ${state.puzzle.editionTag} · ${com.example.data.PuzzleCatalog.tierDescription(state.puzzle.difficultyLevel)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = gridleColors.mutedInk,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = onOpenStats,
                        modifier = Modifier.testTag("top_stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = stringResource(R.string.cd_stats),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("top_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                val activeWKey = state.activeWordleClueKey
                val activeWClue = activeWKey?.let { state.puzzle.getClue(it) }
                val activeWWord = activeWKey?.let { state.puzzle.wordleWordForClue(it) }

                if (activeWClue != null && activeWWord != null) {
                    androidx.activity.compose.BackHandler(onBack = onCloseClueWordle)
                    WordleGateView(
                        puzzleId = state.puzzle.id,
                        puzzleTitle = state.puzzle.title,
                        anchorWord = activeWWord,
                        anchorClueKey = activeWClue.wordKey,
                        clueTemplate = activeWClue.clueText,
                        wordleState = state.clueWordles[activeWClue.wordKey] ?: com.example.data.model.WordleState(),
                        onBack = onCloseClueWordle,
                        onKeyTap = { ch ->
                            if (state.prefs.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onWordleKeyTap(ch)
                        },
                        onBackspace = {
                            if (state.prefs.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onWordleBackspace()
                        },
                        onSubmit = {
                            val ok = onWordleSubmit()
                            if (state.prefs.hapticsEnabled) {
                                haptics.performHapticFeedback(
                                    if (ok) HapticFeedbackType.LongPress
                                    else HapticFeedbackType.TextHandleMove
                                )
                            }
                        },
                        onProceedToCrossword = onProceedToCrossword,
                        onRetryWordle = onRetryWordle,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {

                // Compact Status Strip (Timer, Checks Budget, Hint, Give Up)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = gridleColors.mutedInk,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = formatTimer(state.elapsedSeconds),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        val checksColor = if (state.checksUsed == 0) {
                            gridleColors.wordleGreenSoft
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                        val checksTextColor = if (state.checksUsed == 0) {
                            gridleColors.wordleGreen
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = checksColor,
                            modifier = Modifier.testTag("checks_remaining_pill")
                        ) {
                            Text(
                                text = if (state.checksUsed == 1) {
                                    stringResource(R.string.label_check_used_singular)
                                } else {
                                    stringResource(R.string.label_checks_used, state.checksUsed)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = checksTextColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = gridleColors.wordleGreenSoft,
                            border = BorderStroke(1.dp, gridleColors.wordleGreen.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenAllClues)
                                .testTag("wordle_progress_chip")
                        ) {
                            Text(
                                text = "Wordles ${state.unlockedWordleCount}/${state.puzzle.clues.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = gridleColors.wordleGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (state.status != PuzzleStatus.IN_PROGRESS) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (state.status) {
                                    PuzzleStatus.WON -> gridleColors.wordleGreen
                                    PuzzleStatus.GAVE_UP -> gridleColors.hintGold
                                    else -> gridleColors.warning
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onReopenResult)
                                    .testTag("view_result_chip")
                            ) {
                                Text(
                                    text = when (state.status) {
                                        PuzzleStatus.WON -> "Result"
                                        PuzzleStatus.GAVE_UP -> "Stats"
                                        else -> "Retry"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = gridleColors.onFeedback,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            // Give Up button
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = gridleColors.warning.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, gridleColors.warning.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onRequestGiveUp)
                                    .testTag("give_up_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Flag,
                                        contentDescription = stringResource(R.string.cd_give_up),
                                        tint = gridleColors.warning,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.label_give_up),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = gridleColors.warning
                                    )
                                }
                            }
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val isWideLayout = maxWidth >= 680.dp

                    if (isWideLayout) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                CrosswordGrid(
                                    puzzle = state.puzzle,
                                    gridLetters = state.gridLetters,
                                    lockedCells = state.lockedCells,
                                    wordHistories = state.wordHistories,
                                    selectedCell = state.selectedCell,
                                    activeClue = activeClue,
                                    flipEvent = state.flipEvent,
                                    shakeCounter = state.shakeCounter,
                                    onCellTap = { cell ->
                                        if (state.prefs.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onCellTap(cell)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 8.dp)
                                )

                                GameKeyboard(
                                    keyStates = state.keyboardStates,
                                    canSubmit = activeWordComplete && !activeWordSolved,
                                    enabled = state.isCurrentPuzzleActive && activeClue != null,
                                    onKeyTap = { ch ->
                                        if (state.prefs.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onKeyTap(ch)
                                    },
                                    onBackspace = {
                                        if (state.prefs.hapticsEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onBackspace()
                                    },
                                    onCheck = {
                                        val ok = onCheckWord()
                                        if (state.prefs.hapticsEnabled) {
                                            haptics.performHapticFeedback(
                                                if (ok) HapticFeedbackType.LongPress
                                                else HapticFeedbackType.TextHandleMove
                                            )
                                        }
                                    },
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val actCW = activeClue?.let { state.clueWordles[it.wordKey] }
                                val actUnlocked = state.status != PuzzleStatus.IN_PROGRESS || actCW?.unlockedCrossword == true
                                val actLabel = if (actCW?.status == com.example.data.model.WordleStatus.WON) "${actCW.guesses.size}/6" else null
                                ClueBar(
                                    clue = activeClue,
                                    isSolved = activeWordSolved,
                                    history = state.activeClueHistory,
                                    onPrevClue = onPrevClue,
                                    onNextClue = onNextClue,
                                    onToggleDirection = onToggleDirection,
                                    onOpenAllClues = onOpenAllClues,
                                    wordleClueWord = activeClue?.let { state.puzzle.wordleWordForClue(it.wordKey) },
                                    isWordleUnlocked = actUnlocked,
                                    wordleAttemptsLabel = actLabel,
                                    onOpenWordle = activeClue?.let { c -> { onOpenClueWordle(c.wordKey) } }
                                )

                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    item {
                                        Text(
                                            text = stringResource(R.string.label_across),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = gridleColors.mutedInk
                                        )
                                    }
                                    items(state.puzzle.acrossClueList(), key = { it.wordKey }) { clue ->
                                        val cw = state.clueWordles[clue.wordKey]
                                        val unlocked = state.status != PuzzleStatus.IN_PROGRESS || cw?.unlockedCrossword == true
                                        val attLabel = if (cw?.status == com.example.data.model.WordleStatus.WON) "${cw.guesses.size}/6" else null
                                        ClueListItemRow(
                                            clue = clue,
                                            isSelected = clue.wordKey == activeClue?.wordKey,
                                            isSolved = clue.cells.all { it in state.lockedCells },
                                            attemptsCount = state.wordHistories[clue.wordKey]?.size ?: 0,
                                            wordleClueWord = state.puzzle.wordleWordForClue(clue.wordKey),
                                            isWordleUnlocked = unlocked,
                                            wordleAttemptsLabel = attLabel,
                                            onOpenWordle = { onOpenClueWordle(clue.wordKey) },
                                            onClick = { onSelectClue(clue) }
                                        )
                                    }
                                    item {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = stringResource(R.string.label_down),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = gridleColors.mutedInk
                                        )
                                    }
                                    items(state.puzzle.downClueList(), key = { it.wordKey }) { clue ->
                                        val cw = state.clueWordles[clue.wordKey]
                                        val unlocked = state.status != PuzzleStatus.IN_PROGRESS || cw?.unlockedCrossword == true
                                        val attLabel = if (cw?.status == com.example.data.model.WordleStatus.WON) "${cw.guesses.size}/6" else null
                                        ClueListItemRow(
                                            clue = clue,
                                            isSelected = clue.wordKey == activeClue?.wordKey,
                                            isSolved = clue.cells.all { it in state.lockedCells },
                                            attemptsCount = state.wordHistories[clue.wordKey]?.size ?: 0,
                                            wordleClueWord = state.puzzle.wordleWordForClue(clue.wordKey),
                                            isWordleUnlocked = unlocked,
                                            wordleAttemptsLabel = attLabel,
                                            onOpenWordle = { onOpenClueWordle(clue.wordKey) },
                                            onClick = { onSelectClue(clue) }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            CrosswordGrid(
                                puzzle = state.puzzle,
                                gridLetters = state.gridLetters,
                                lockedCells = state.lockedCells,
                                wordHistories = state.wordHistories,
                                selectedCell = state.selectedCell,
                                activeClue = activeClue,
                                flipEvent = state.flipEvent,
                                shakeCounter = state.shakeCounter,
                                onCellTap = { cell ->
                                    if (state.prefs.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onCellTap(cell)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 6.dp)
                            )

                            val actCW = activeClue?.let { state.clueWordles[it.wordKey] }
                            val actUnlocked = state.status != PuzzleStatus.IN_PROGRESS || actCW?.unlockedCrossword == true
                            val actLabel = if (actCW?.status == com.example.data.model.WordleStatus.WON) "${actCW.guesses.size}/6" else null
                            ClueBar(
                                clue = activeClue,
                                isSolved = activeWordSolved,
                                history = state.activeClueHistory,
                                onPrevClue = onPrevClue,
                                onNextClue = onNextClue,
                                onToggleDirection = onToggleDirection,
                                onOpenAllClues = onOpenAllClues,
                                modifier = Modifier.padding(bottom = 10.dp),
                                wordleClueWord = activeClue?.let { state.puzzle.wordleWordForClue(it.wordKey) },
                                isWordleUnlocked = actUnlocked,
                                wordleAttemptsLabel = actLabel,
                                onOpenWordle = activeClue?.let { c -> { onOpenClueWordle(c.wordKey) } }
                            )

                            GameKeyboard(
                                keyStates = state.keyboardStates,
                                canSubmit = activeWordComplete && !activeWordSolved,
                                enabled = state.isCurrentPuzzleActive && activeClue != null,
                                onKeyTap = { ch ->
                                    if (state.prefs.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onKeyTap(ch)
                                },
                                onBackspace = {
                                    if (state.prefs.hapticsEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onBackspace()
                                },
                                onCheck = {
                                    val ok = onCheckWord()
                                    if (state.prefs.hapticsEnabled) {
                                        haptics.performHapticFeedback(
                                            if (ok) HapticFeedbackType.LongPress
                                            else HapticFeedbackType.TextHandleMove
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .padding(bottom = 10.dp)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            )
                        }
                    }
                }
                } // end crossword phase
            }

            AnimatedVisibility(
                visible = state.toastEvent != null,
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 68.dp)
            ) {
                val toast = state.toastEvent
                if (toast != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (toast.isWarning) gridleColors.warning
                        else MaterialTheme.colorScheme.onBackground,
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = toast.message,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (toast.isWarning) gridleColors.onFeedback
                            else MaterialTheme.colorScheme.background,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
            val animMode = state.penguinAnimationMode
            if (animMode != null) {
                GriddleMascotOverlay(
                    mode = animMode,
                    mascotIndex = state.puzzle.id + state.penguinAnimationSeq,
                    replayKey = state.penguinAnimationSeq,
                    onFinished = onFinishPenguinAnimation
                )
            }
        }
    }

    if (state.showTutorialDialog) {
        HowToPlayDialog(onDismiss = onCloseTutorial)
    }

    if (state.showGiveUpDialog) {
        GiveUpConfirmDialog(
            isAnonymous = state.isAnonymous,
            onConfirm = onConfirmGiveUp,
            onDismiss = onCancelGiveUp
        )
    }

    if (state.showChangeNameDialog) {
        ChangeNameDialog(
            currentName = state.playerName,
            isSaving = state.isSavingName,
            errorMessage = state.nameError,
            onSave = onSavePlayerName,
            onDismiss = onCloseChangeName
        )
    }

    if (state.showStatsDialog) {
        StatsDialog(stats = state.stats, onDismiss = onCloseStats)
    }

    if (state.showSettingsDialog) {
        SettingsDialog(
            playerName = state.playerName,
            isAnonymous = state.isAnonymous,
            darkTheme = state.prefs.darkTheme,
            zenMode = state.prefs.zenMode,
            hapticsEnabled = state.prefs.hapticsEnabled,
            onChangeName = {
                onCloseSettings()
                onOpenChangeName()
            },
            onToggleDark = onToggleDarkTheme,
            onToggleZen = onToggleZenMode,
            onToggleHaptics = onToggleHaptics,
            onResetPuzzle = onResetPuzzle,
            onSignIn = {
                onCloseSettings()
                onSignIn()
            },
            onSignOut = {
                onCloseSettings()
                onSignOut()
            },
            onDismiss = onCloseSettings
        )
    }

    if (state.showResultDialog) {
        ResultDialog(
            puzzle = state.puzzle,
            playerName = state.playerName,
            status = state.status,
            checksUsed = state.checksUsed,
            elapsedSeconds = state.elapsedSeconds,
            solvedCells = state.lastResultSolvedCells,
            isZen = state.isZenSession,
            streak = state.stats.currentStreak,
            lockedCells = state.lockedCells,
            clueTimings = state.clueSolveTimings,
            wordlesUsed = state.unlockedWordleCount,
            onlinePostState = state.onlinePostState,
            onRetryPost = onRetryPost,
            onSignInClick = onSignIn,
            onOpenFeed = onOpenFeed,
            onShare = ::shareResult,
            onNextPuzzle = onNextPuzzle,
            onPlayAgain = onResetPuzzle,
            onReviewBoard = onReviewBoard,
            onReplayAnimation = onReplayPenguinAnimation,
            mascotIndex = state.puzzle.id + state.penguinAnimationSeq
        )
    }

    if (state.showAllCluesSheet) {
        AllCluesBottomSheet(
            puzzle = state.puzzle,
            activeClue = activeClue,
            lockedCells = state.lockedCells,
            wordHistories = state.wordHistories,
            clueWordles = state.clueWordles,
            revealAllWordles = state.status != PuzzleStatus.IN_PROGRESS,
            onOpenClueWordle = onOpenClueWordle,
            onSelectClue = onSelectClue,
            onDismiss = onCloseAllClues
        )
    }

    if (state.showWordleRecapDialog) {
        WordleRecapDialog(
            puzzle = state.puzzle,
            wordleState = state.wordleState,
            onDismiss = onCloseWordleRecap
        )
    }
}
