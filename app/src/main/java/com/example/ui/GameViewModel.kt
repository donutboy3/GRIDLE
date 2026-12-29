package com.example.ui

import android.content.SharedPreferences
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GridleRepository
import com.example.data.PuzzleCatalog
import com.example.data.SavedPuzzleState
import com.example.data.local.AppPreferencesEntity
import com.example.data.model.CellKey
import com.example.data.model.Direction
import com.example.data.model.GameStats
import com.example.data.model.LetterFeedback
import com.example.data.model.PuzzleClue
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import com.example.data.model.WordGuess
import com.example.data.model.WordleState
import com.example.data.model.WordleStatus
import com.example.data.online.FeedUiState
import com.example.data.online.OnlineGameResult
import com.example.data.online.OnlinePostState
import com.example.data.online.OnlineRepository
import com.example.game.ClueSolveTiming
import com.example.game.WordleEvaluator
import com.example.ui.components.GriddleAnimationMode
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveScreen {
    GAME,
    ARCHIVE,
    FEED
}

@Immutable
data class FlipAnimationEvent(
    val id: Int = 0,
    val cells: List<CellKey> = emptyList(),
    val feedbacks: List<LetterFeedback> = emptyList()
)

@Immutable
data class ToastEvent(
    val id: Int = 0,
    val message: String = "",
    val isWarning: Boolean = false
)

@Immutable
data class GameUiState(
    val isLoaded: Boolean = false,
    val isAnonymous: Boolean = false,
    val isProfileLoaded: Boolean = false,
    val hasProfileDoc: Boolean = false,
    val playerName: String = "",
    val suggestedName: String = "",
    val isSavingName: Boolean = false,
    val nameError: String? = null,
    val showChangeNameDialog: Boolean = false,
    val showGiveUpDialog: Boolean = false,
    val onlinePostState: OnlinePostState = OnlinePostState.Idle,
    val lastResultSolvedCells: Int = 0,
    val currentScreen: ActiveScreen = ActiveScreen.GAME,
    val puzzle: PuzzleDefinition = PuzzleCatalog.getTodayPuzzle(),
    val gridLetters: Map<CellKey, Char> = emptyMap(),
    val lockedCells: Set<CellKey> = emptySet(),
    val wordHistories: Map<String, List<WordGuess>> = emptyMap(),
    val selectedCell: CellKey? = CellKey(0, 2),
    val activeDirection: Direction = Direction.ACROSS,
    val checksUsed: Int = 0,
    val hintsUsed: Int = 0,
    val elapsedSeconds: Int = 0,
    val clueSolveTimings: Map<String, ClueSolveTiming> = emptyMap(),
    val lastClueSolvedAtSeconds: Int = 0,
    val status: PuzzleStatus = PuzzleStatus.IN_PROGRESS,
    val isZenSession: Boolean = false,
    val prefs: AppPreferencesEntity = AppPreferencesEntity(),
    val allProgress: Map<Int, SavedPuzzleState> = emptyMap(),
    val stats: GameStats = GameStats(),
    val flipEvent: FlipAnimationEvent = FlipAnimationEvent(),
    val shakeCounter: Int = 0,
    val toastEvent: ToastEvent? = null,
    val showTutorialDialog: Boolean = false,
    val showStatsDialog: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val showResultDialog: Boolean = false,
    val showAllCluesSheet: Boolean = false,
    val wordleState: WordleState = WordleState(),
    val clueWordles: Map<String, WordleState> = emptyMap(),
    val activeWordleClueKey: String? = null,
    val showWordleRecapDialog: Boolean = false,
    val penguinAnimationMode: GriddleAnimationMode? = null,
    val penguinAnimationSeq: Int = 0
) {
    val activeClue: PuzzleClue?
        get() = selectedCell?.let { puzzle.getClueForCell(it, activeDirection) }

    val activeClueHistory: List<WordGuess>
        get() = activeClue?.let { wordHistories[it.wordKey].orEmpty() }.orEmpty()

    val keyboardStates: Map<Char, LetterFeedback>
        get() = WordleEvaluator.computeKeyboardStates(
            clue = activeClue,
            history = activeClueHistory,
            lockedCells = lockedCells,
            puzzle = puzzle
        )

    val checksRemaining: Int
        get() = (puzzle.maxChecks - checksUsed).coerceAtLeast(0)

    val hintsRemaining: Int
        get() = (puzzle.maxHints - hintsUsed).coerceAtLeast(0)

    val needsPlayerName: Boolean
        get() = !isAnonymous && isProfileLoaded && playerName.isBlank()

    val isCurrentPuzzleActive: Boolean
        get() = status == PuzzleStatus.IN_PROGRESS

    val isWordlePhase: Boolean
        get() = activeWordleClueKey != null

    val unlockedWordleCount: Int
        get() = puzzle.clues.count { clueWordles[it.wordKey]?.unlockedCrossword == true }
}

class GameViewModel(
    private val repository: GridleRepository,
    private val onlineRepository: OnlineRepository?,
    val currentUserId: String,
    googleDisplayName: String,
    val isAnonymous: Boolean = false,
    private val wordlePrefs: SharedPreferences? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameUiState(
            isAnonymous = isAnonymous,
            isProfileLoaded = isAnonymous,
            playerName = if (isAnonymous) ANONYMOUS_PLAYER_NAME else "",
            suggestedName = if (isAnonymous) "" else googleDisplayName.trim().take(24)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    val feedState: StateFlow<FeedUiState> = if (isAnonymous || onlineRepository == null || currentUserId.isBlank()) {
        flowOf<FeedUiState>(FeedUiState.RequiresSignIn)
    } else {
        onlineRepository.observePublicFeed(currentUserId)
            .map<List<OnlineGameResult>, FeedUiState> { FeedUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing public feed", rootError)
                emit(FeedUiState.Error(rootError.message ?: "Failed to load online stats feed."))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = if (isAnonymous) FeedUiState.RequiresSignIn else FeedUiState.Loading
    )

    private var timerJob: Job? = null
    private var isAppInForeground: Boolean = true
    private var toastSeq = 0
    private var flipSeq = 0
    private var wordleFlipSeq = 0

    init {
        viewModelScope.launch {
            launch {
                repository.preferences.collect { prefs ->
                    _uiState.update { it.copy(prefs = prefs) }
                }
            }
            launch {
                repository.allSavedProgress.collect { progressMap ->
                    _uiState.update {
                        it.copy(
                            allProgress = progressMap,
                            stats = repository.computeStats(progressMap)
                        )
                    }
                }
            }
            if (!isAnonymous && onlineRepository != null && currentUserId.isNotBlank()) {
                launch {
                    onlineRepository.observeMyProfile(currentUserId)
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            Log.w(TAG, "Error observing profile", firestoreError ?: error)
                            _uiState.update { it.copy(isProfileLoaded = true) }
                        }
                        .collect { profile ->
                            _uiState.update {
                                it.copy(
                                    isProfileLoaded = true,
                                    hasProfileDoc = profile != null,
                                    playerName = profile?.playerName ?: it.playerName
                                )
                            }
                        }
                }
            }

            val initialPrefs = repository.preferences.first()
            val allSaved = repository.allSavedProgress.first()
            val hasStaleProgress = allSaved.values.any {
                it.status != PuzzleStatus.IN_PROGRESS && it.completedAtEpochMs < PuzzleCatalog.STATS_RESET_EPOCH_MS
            }
            if (hasStaleProgress) {
                repository.clearAllProgress()
            }
            val startupPuzzle = PuzzleCatalog.getTodayPuzzle()
            loadPuzzleInternal(startupPuzzle.id, initialPrefs)
            _uiState.update {
                it.copy(
                    isLoaded = true,
                    showTutorialDialog = !initialPrefs.hasSeenTutorial
                )
            }
            startTimerLoop()
        }
    }

    private suspend fun loadPuzzleInternal(puzzleId: Int, prefs: AppPreferencesEntity) {
        val puzzle = PuzzleCatalog.getPuzzleById(puzzleId)
        val saved = repository.getSavedProgress(puzzleId)
        val firstClue = puzzle.acrossClueList().firstOrNull() ?: puzzle.clues.first()

        val savedWordle = loadWordleState(puzzleId, puzzle.wordleTargetWord)
        val hasExistingCrosswordWork = saved != null && (
            saved.status != PuzzleStatus.IN_PROGRESS ||
                saved.lockedCells.isNotEmpty() ||
                saved.wordHistories.isNotEmpty()
            )
        val resolvedWordle = savedWordle ?: WordleState(
            unlockedCrossword = hasExistingCrosswordWork
        )

        val loadedClueWordles = loadAllClueWordles(puzzle)

        if (saved != null) {
            val initialCell = firstClue.cells.firstOrNull { it !in saved.lockedCells }
                ?: firstClue.cells.first()
            _uiState.update {
                it.copy(
                    puzzle = puzzle,
                    gridLetters = saved.gridLetters,
                    lockedCells = saved.lockedCells,
                    wordHistories = saved.wordHistories,
                    checksUsed = saved.checksUsed,
                    hintsUsed = saved.hintsUsed,
                    elapsedSeconds = saved.elapsedSeconds,
                    clueSolveTimings = emptyMap(),
                    lastClueSolvedAtSeconds = saved.elapsedSeconds,
                    status = saved.status,
                    isZenSession = saved.isZenSession,
                    clueWordles = loadedClueWordles,
                    activeWordleClueKey = null,
                    selectedCell = initialCell,
                    activeDirection = firstClue.direction,
                    onlinePostState = OnlinePostState.Idle,
                    lastResultSolvedCells = saved.lockedCells.size,
                    showResultDialog = false,
                    showGiveUpDialog = false,
                    showAllCluesSheet = false,
                    showWordleRecapDialog = false,
                    penguinAnimationMode = null,
                    flipEvent = FlipAnimationEvent()
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    puzzle = puzzle,
                    gridLetters = emptyMap(),
                    lockedCells = emptySet(),
                    wordHistories = emptyMap(),
                    checksUsed = 0,
                    hintsUsed = 0,
                    elapsedSeconds = 0,
                    clueSolveTimings = emptyMap(),
                    lastClueSolvedAtSeconds = 0,
                    status = PuzzleStatus.IN_PROGRESS,
                    isZenSession = prefs.zenMode,
                    clueWordles = loadedClueWordles,
                    activeWordleClueKey = null,
                    selectedCell = firstClue.cells.first(),
                    activeDirection = firstClue.direction,
                    onlinePostState = OnlinePostState.Idle,
                    lastResultSolvedCells = 0,
                    showResultDialog = false,
                    showGiveUpDialog = false,
                    showAllCluesSheet = false,
                    showWordleRecapDialog = false,
                    penguinAnimationMode = null,
                    flipEvent = FlipAnimationEvent()
                )
            }
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                val shouldTick = isAppInForeground &&
                    state.isLoaded &&
                    !state.needsPlayerName &&
                    state.currentScreen == ActiveScreen.GAME &&
                    state.status == PuzzleStatus.IN_PROGRESS &&
                    !state.isWordlePhase &&
                    !state.showTutorialDialog &&
                    !state.showStatsDialog &&
                    !state.showSettingsDialog &&
                    !state.showResultDialog &&
                    !state.showGiveUpDialog &&
                    !state.showChangeNameDialog &&
                    !state.showWordleRecapDialog &&
                    state.penguinAnimationMode == null
                if (shouldTick) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                    if (_uiState.value.elapsedSeconds % 5 == 0) {
                        persistCurrentState()
                    }
                }
                scheduleTickCount++
                if (scheduleTickCount % 15 == 0) {
                    checkWeeklyRollover()
                }
            }
        }
    }

    private var scheduleTickCount: Int = 0
    private var lastObservedWeekIndex: Int = PuzzleCatalog.currentWeekIndex()

    private fun checkWeeklyRollover() {
        val currentWeek = PuzzleCatalog.currentWeekIndex()
        if (currentWeek != lastObservedWeekIndex) {
            lastObservedWeekIndex = currentWeek
            val newToday = PuzzleCatalog.getTodayPuzzle()
            val weekNum = currentWeek + 1
            showToast(
                "Week $weekNum is live! ${newToday.editionTag} (${newToday.dayOfWeekName}) unlocked",
                isWarning = false
            )
            val state = _uiState.value
            val onOldWeek = !PuzzleCatalog.isInCurrentWeek(state.puzzle)
            if (onOldWeek && state.status != PuzzleStatus.IN_PROGRESS) {
                openPuzzle(newToday.id)
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        isAppInForeground = inForeground
        if (inForeground) {
            checkWeeklyRollover()
        } else {
            persistCurrentState()
        }
    }

    fun savePlayerName(rawName: String) {
        if (isAnonymous || onlineRepository == null) return
        val state = _uiState.value
        val trimmed = rawName.trim()
        if (trimmed.length < 2 || trimmed.length > 24) {
            _uiState.update { it.copy(nameError = "Please enter 2 to 24 characters.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingName = true, nameError = null) }
            val result = onlineRepository.savePlayerName(trimmed, state.hasProfileDoc)
            result.onSuccess { savedName ->
                _uiState.update {
                    it.copy(
                        isSavingName = false,
                        hasProfileDoc = true,
                        playerName = savedName,
                        nameError = null,
                        showChangeNameDialog = false,
                        toastEvent = ToastEvent(
                            id = ++toastSeq,
                            message = "Playing as $savedName",
                            isWarning = false
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSavingName = false,
                        nameError = err.localizedMessage ?: "Couldn't save name."
                    )
                }
            }
        }
    }

    fun navigateToArchive() {
        persistCurrentState()
        _uiState.update { it.copy(currentScreen = ActiveScreen.ARCHIVE) }
    }

    fun navigateToFeed() {
        persistCurrentState()
        _uiState.update {
            it.copy(
                currentScreen = ActiveScreen.FEED,
                showResultDialog = false,
                penguinAnimationMode = null
            )
        }
    }

    fun navigateToGame() {
        _uiState.update { it.copy(currentScreen = ActiveScreen.GAME) }
    }

    fun openPuzzle(puzzleId: Int) {
        val target = PuzzleCatalog.getPuzzleById(puzzleId)
        if (!PuzzleCatalog.isInCurrentWeek(target)) {
            showToast(
                "Only this week is published · Week ${PuzzleCatalog.currentWeekIndex() + 1}",
                isWarning = true
            )
            return
        }
        if (!PuzzleCatalog.isPublished(target)) {
            showToast(
                "Unlocks ${PuzzleCatalog.formatPublishDate(target)} (${target.dayOfWeekName} · Lv ${target.difficultyLevel})",
                isWarning = true
            )
            return
        }
        viewModelScope.launch {
            val prefs = repository.getPreferencesOnce()
            repository.updatePreferences { it.copy(currentPuzzleId = puzzleId) }
            loadPuzzleInternal(puzzleId, prefs)
            _uiState.update { it.copy(currentScreen = ActiveScreen.GAME) }
        }
    }

    fun openNextPuzzle() {
        val currentId = _uiState.value.puzzle.id
        val published = PuzzleCatalog.publishedPuzzles()
        if (published.isEmpty()) return
        val idx = published.indexOfFirst { it.id == currentId }
        val next = published[(idx + 1) % published.size]
        openPuzzle(next.id)
    }

    fun selectCell(cell: CellKey) {
        val state = _uiState.value
        if (state.puzzle.isBlack(cell.row, cell.col)) return
        if (state.selectedCell == cell) {
            toggleDirection()
        } else {
            val hasCurrentDir = state.puzzle.clues.any {
                it.direction == state.activeDirection && it.contains(cell)
            }
            val newDir = if (hasCurrentDir) {
                state.activeDirection
            } else {
                if (state.activeDirection == Direction.ACROSS) Direction.DOWN else Direction.ACROSS
            }
            _uiState.update { it.copy(selectedCell = cell, activeDirection = newDir) }
        }
    }

    fun toggleDirection() {
        val state = _uiState.value
        val selected = state.selectedCell ?: return
        val alt = if (state.activeDirection == Direction.ACROSS) Direction.DOWN else Direction.ACROSS
        val hasAlt = state.puzzle.clues.any { it.direction == alt && it.contains(selected) }
        if (hasAlt) {
            _uiState.update { it.copy(activeDirection = alt) }
        }
    }

    fun selectClue(clue: PuzzleClue) {
        val state = _uiState.value
        val target = clue.cells.firstOrNull { it !in state.lockedCells } ?: clue.cells.first()
        _uiState.update {
            it.copy(
                selectedCell = target,
                activeDirection = clue.direction,
                showAllCluesSheet = false
            )
        }
    }

    fun moveToAdjacentClue(delta: Int) {
        val state = _uiState.value
        val all = state.puzzle.clues
        if (all.isEmpty()) return
        val currentIdx = all.indexOfFirst { it.wordKey == state.activeClue?.wordKey }
        val nextIdx = if (currentIdx == -1) {
            if (delta >= 0) 0 else all.lastIndex
        } else {
            (currentIdx + delta + all.size) % all.size
        }
        selectClue(all[nextIdx])
    }

    fun onKeyTap(letter: Char) {
        val state = _uiState.value
        if (state.status != PuzzleStatus.IN_PROGRESS) return
        val clue = state.activeClue ?: return
        val ch = letter.uppercaseChar()

        val currentCell = state.selectedCell ?: return
        val targetCell = if (currentCell in clue.cells && currentCell !in state.lockedCells) {
            currentCell
        } else {
            clue.cells.firstOrNull { it !in state.lockedCells && state.gridLetters[it] == null }
                ?: clue.cells.firstOrNull { it !in state.lockedCells }
                ?: return
        }

        val updatedLetters = state.gridLetters.toMutableMap().apply { this[targetCell] = ch }
        val currentPos = clue.cells.indexOf(targetCell)
        val nextCell = ((currentPos + 1) until clue.cells.size)
            .map { clue.cells[it] }
            .firstOrNull { it !in state.lockedCells && updatedLetters[it] == null }
            ?: ((currentPos + 1) until clue.cells.size)
                .map { clue.cells[it] }
                .firstOrNull { it !in state.lockedCells }
            ?: targetCell

        _uiState.update {
            it.copy(gridLetters = updatedLetters, selectedCell = nextCell)
        }
        persistCurrentState()
    }

    fun onBackspace() {
        val state = _uiState.value
        if (state.status != PuzzleStatus.IN_PROGRESS) return
        val clue = state.activeClue ?: return
        val currentCell = state.selectedCell ?: return
        val updatedLetters = state.gridLetters.toMutableMap()

        if (currentCell !in state.lockedCells && updatedLetters[currentCell] != null) {
            updatedLetters.remove(currentCell)
            _uiState.update { it.copy(gridLetters = updatedLetters) }
            persistCurrentState()
            return
        }

        val pos = clue.cells.indexOf(currentCell)
        val prevCell = (pos - 1 downTo 0)
            .map { clue.cells[it] }
            .firstOrNull { it !in state.lockedCells }

        if (prevCell != null) {
            updatedLetters.remove(prevCell)
            _uiState.update { it.copy(gridLetters = updatedLetters, selectedCell = prevCell) }
            persistCurrentState()
        }
    }

    fun onCheckWord(): Boolean {
        val state = _uiState.value
        if (state.status != PuzzleStatus.IN_PROGRESS) return false
        val clue = state.activeClue ?: return false

        if (clue.cells.all { it in state.lockedCells }) {
            moveToNextUnsolvedClue()
            return false
        }

        val guessChars = clue.cells.map { cell ->
            if (cell in state.lockedCells) state.puzzle.answerCharAt(cell.row, cell.col)
            else state.gridLetters[cell]
        }

        if (guessChars.any { it == null }) {
            _uiState.update {
                it.copy(
                    shakeCounter = it.shakeCounter + 1,
                    toastEvent = ToastEvent(
                        id = ++toastSeq,
                        message = "Fill all ${clue.length} letters first",
                        isWarning = true
                    )
                )
            }
            return false
        }

        val guessStr = guessChars.joinToString("")
        val feedbacks = WordleEvaluator.evaluateGuess(guessStr, clue.answer)

        val updatedLocked = state.lockedCells.toMutableSet()
        val updatedLetters = state.gridLetters.toMutableMap()

        clue.cells.forEachIndexed { idx, cell ->
            if (feedbacks[idx] == LetterFeedback.CORRECT) {
                updatedLocked.add(cell)
                updatedLetters[cell] = clue.answer[idx]
            }
        }

        val updatedHistories = state.wordHistories.toMutableMap()
        val oldList = updatedHistories[clue.wordKey].orEmpty()
        updatedHistories[clue.wordKey] = oldList + WordGuess(guessStr, feedbacks)

        val isWrongGuess = feedbacks.any { it != LetterFeedback.CORRECT }
        val newChecks = if (isWrongGuess) state.checksUsed + 1 else state.checksUsed
        val allSolved = updatedLocked.containsAll(state.puzzle.whiteCells)
        val outOfChecks = false

        val newStatus = when {
            allSolved -> PuzzleStatus.WON
            outOfChecks -> PuzzleStatus.LOST
            else -> PuzzleStatus.IN_PROGRESS
        }

        val wordSolvedNow = clue.cells.all { it in updatedLocked }
        val toastMsg = when {
            allSolved -> "Brilliant — Gridle solved!"
            outOfChecks -> if (isAnonymous) "Out of checks — sign in to post!" else "Out of checks — stats posted!"
            wordSolvedNow -> "${clue.wordKey} locked in!"
            else -> null
        }

        val nextDirection = if (wordSolvedNow && !allSolved) {
            findNextUnsolvedClue(state.puzzle, clue, updatedLocked)?.direction ?: state.activeDirection
        } else {
            state.activeDirection
        }

        // Record solve timing for any clue that just finished locking in
        val updatedTimings = state.clueSolveTimings.toMutableMap()
        var latestSolvedAt = state.lastClueSolvedAtSeconds
        for (c in state.puzzle.clues) {
            if (c.wordKey !in updatedTimings && c.cells.all { it in updatedLocked }) {
                val wrongOnClue = updatedHistories[c.wordKey].orEmpty()
                    .count { g -> g.feedback.any { it != LetterFeedback.CORRECT } }
                val duration = (state.elapsedSeconds - latestSolvedAt).coerceAtLeast(0)
                updatedTimings[c.wordKey] = ClueSolveTiming(
                    wordKey = c.wordKey,
                    length = c.length,
                    solvedAtSeconds = state.elapsedSeconds,
                    clueDurationSeconds = duration,
                    wrongAttempts = wrongOnClue
                )
            }
        }
        if (updatedTimings.size > state.clueSolveTimings.size) {
            latestSolvedAt = state.elapsedSeconds
        }

        _uiState.update {
            it.copy(
                gridLetters = updatedLetters,
                lockedCells = updatedLocked,
                wordHistories = updatedHistories,
                checksUsed = newChecks,
                clueSolveTimings = updatedTimings,
                lastClueSolvedAtSeconds = latestSolvedAt,
                status = newStatus,
                lastResultSolvedCells = updatedLocked.size,
                selectedCell = null,
                activeDirection = nextDirection,
                flipEvent = FlipAnimationEvent(
                    id = ++flipSeq,
                    cells = clue.cells,
                    feedbacks = feedbacks
                ),
                toastEvent = toastMsg?.let { msg ->
                    ToastEvent(id = ++toastSeq, message = msg, isWarning = outOfChecks)
                }
            )
        }

        persistCurrentState(
            completedAtOverride = if (newStatus != PuzzleStatus.IN_PROGRESS) System.currentTimeMillis() else null
        )

        if (newStatus != PuzzleStatus.IN_PROGRESS) {
            postCurrentResultOnline(solvedCellsCount = updatedLocked.size, status = newStatus)
            val animMode = if (newStatus == PuzzleStatus.WON) GriddleAnimationMode.WIN else GriddleAnimationMode.LOSS
            viewModelScope.launch {
                delay(650L)
                _uiState.update {
                    it.copy(
                        penguinAnimationMode = animMode,
                        penguinAnimationSeq = it.penguinAnimationSeq + 1,
                        showResultDialog = false
                    )
                }
            }
        }
        return true
    }

    fun confirmGiveUp() {
        val state = _uiState.value
        if (state.status != PuzzleStatus.IN_PROGRESS) return
        val solvedBeforeGiveUp = state.lockedCells.size
        val revealedLetters = state.gridLetters.toMutableMap()
        val revealedLocked = state.lockedCells.toMutableSet()
        for (cell in state.puzzle.whiteCells) {
            revealedLetters[cell] = state.puzzle.answerCharAt(cell.row, cell.col)
            revealedLocked.add(cell)
        }

        _uiState.update {
            it.copy(
                gridLetters = revealedLetters,
                lockedCells = revealedLocked,
                status = PuzzleStatus.GAVE_UP,
                lastResultSolvedCells = solvedBeforeGiveUp,
                showGiveUpDialog = false,
                showResultDialog = false,
                penguinAnimationMode = GriddleAnimationMode.LOSS,
                penguinAnimationSeq = it.penguinAnimationSeq + 1,
                toastEvent = ToastEvent(
                    id = ++toastSeq,
                    message = if (isAnonymous) {
                        "Solution revealed — sign in to post!"
                    } else {
                        "Solution revealed — posting stats!"
                    },
                    isWarning = false
                )
            )
        }

        persistCurrentState(completedAtOverride = System.currentTimeMillis())
        postCurrentResultOnline(solvedCellsCount = solvedBeforeGiveUp, status = PuzzleStatus.GAVE_UP)
    }

    fun retryPostCurrentResult() {
        val state = _uiState.value
        if (state.status == PuzzleStatus.IN_PROGRESS) return
        postCurrentResultOnline(
            solvedCellsCount = state.lastResultSolvedCells,
            status = state.status
        )
    }

    private fun postCurrentResultOnline(solvedCellsCount: Int, status: PuzzleStatus) {
        if (isAnonymous || onlineRepository == null) {
            _uiState.update { it.copy(onlinePostState = OnlinePostState.SignInRequired) }
            return
        }
        val state = _uiState.value
        val name = state.playerName.ifBlank { state.suggestedName }.ifBlank { "Player" }
        viewModelScope.launch {
            _uiState.update { it.copy(onlinePostState = OnlinePostState.Posting) }
            val result = onlineRepository.postGameResult(
                playerName = name,
                puzzle = state.puzzle,
                status = status,
                checksUsed = state.checksUsed,
                hintsUsed = state.unlockedWordleCount,
                elapsedSeconds = state.elapsedSeconds,
                solvedCells = solvedCellsCount,
                zenMode = state.isZenSession
            )
            result.onSuccess {
                _uiState.update { it.copy(onlinePostState = OnlinePostState.Posted) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        onlinePostState = OnlinePostState.Failed(
                            err.localizedMessage ?: "Could not post stats online."
                        )
                    )
                }
            }
        }
    }

    fun deleteOnlineResult(resultId: String) {
        if (isAnonymous || onlineRepository == null) return
        viewModelScope.launch {
            val res = onlineRepository.deleteMyResult(resultId)
            res.onSuccess {
                _uiState.update {
                    it.copy(toastEvent = ToastEvent(++toastSeq, "Deleted posted result"))
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        toastEvent = ToastEvent(
                            ++toastSeq,
                            err.localizedMessage ?: "Could not delete result",
                            isWarning = true
                        )
                    )
                }
            }
        }
    }

    fun resetCurrentPuzzle() {
        val puzzle = _uiState.value.puzzle
        viewModelScope.launch {
            repository.deleteProgress(puzzle.id)
            clearWordleState(puzzle.id)
            val firstClue = puzzle.acrossClueList().firstOrNull() ?: puzzle.clues.first()
            _uiState.update {
                it.copy(
                    gridLetters = emptyMap(),
                    lockedCells = emptySet(),
                    wordHistories = emptyMap(),
                    checksUsed = 0,
                    hintsUsed = 0,
                    elapsedSeconds = 0,
                    clueSolveTimings = emptyMap(),
                    lastClueSolvedAtSeconds = 0,
                    status = PuzzleStatus.IN_PROGRESS,
                    isZenSession = it.prefs.zenMode,
                    wordleState = WordleState(),
                    clueWordles = emptyMap(),
                    activeWordleClueKey = null,
                    onlinePostState = OnlinePostState.Idle,
                    lastResultSolvedCells = 0,
                    selectedCell = firstClue.cells.first(),
                    activeDirection = firstClue.direction,
                    showResultDialog = false,
                    showSettingsDialog = false,
                    showGiveUpDialog = false,
                    showWordleRecapDialog = false,
                    penguinAnimationMode = null,
                    flipEvent = FlipAnimationEvent(),
                    toastEvent = ToastEvent(id = ++toastSeq, message = "Puzzle reset")
                )
            }
        }
    }

    fun openClueWordle(wordKey: String) {
        val state = _uiState.value
        val clue = state.puzzle.getClue(wordKey) ?: return
        if (state.puzzle.wordleWordForClue(wordKey).isNullOrBlank()) return
        val existing = state.clueWordles[wordKey] ?: WordleState()
        _uiState.update {
            it.copy(
                activeWordleClueKey = clue.wordKey,
                wordleState = existing,
                showAllCluesSheet = false
            )
        }
    }

    fun closeClueWordle() {
        _uiState.update { it.copy(activeWordleClueKey = null) }
    }

    fun onWordleKeyTap(letter: Char) {
        val state = _uiState.value
        val clueKey = state.activeWordleClueKey ?: return
        val w = state.clueWordles[clueKey] ?: WordleState()
        if (w.status != WordleStatus.PLAYING || w.currentGuess.length >= w.wordLength) return
        val updated = w.copy(currentGuess = w.currentGuess + letter.uppercaseChar())
        _uiState.update {
            it.copy(
                wordleState = updated,
                clueWordles = it.clueWordles + (clueKey to updated)
            )
        }
    }

    fun onWordleBackspace() {
        val state = _uiState.value
        val clueKey = state.activeWordleClueKey ?: return
        val w = state.clueWordles[clueKey] ?: return
        if (w.status != WordleStatus.PLAYING || w.currentGuess.isEmpty()) return
        val updated = w.copy(currentGuess = w.currentGuess.dropLast(1))
        _uiState.update {
            it.copy(
                wordleState = updated,
                clueWordles = it.clueWordles + (clueKey to updated)
            )
        }
    }

    fun onWordleSubmit(): Boolean {
        val state = _uiState.value
        val clueKey = state.activeWordleClueKey ?: return false
        val w = state.clueWordles[clueKey] ?: WordleState()
        if (w.status != WordleStatus.PLAYING) return false
        if (w.currentGuess.length < w.wordLength) {
            val shaken = w.copy(shakeCounter = w.shakeCounter + 1)
            _uiState.update {
                it.copy(
                    wordleState = shaken,
                    clueWordles = it.clueWordles + (clueKey to shaken),
                    toastEvent = ToastEvent(
                        id = ++toastSeq,
                        message = "Enter ${w.wordLength} letters",
                        isWarning = true
                    )
                )
            }
            return false
        }
        val targetWord = state.puzzle.wordleWordForClue(clueKey) ?: return false
        val guessStr = w.currentGuess.uppercase()
        if (!com.example.game.WordleDictionary.isValidWord(guessStr, targetWord)) {
            val shaken = w.copy(shakeCounter = w.shakeCounter + 1)
            _uiState.update {
                it.copy(
                    wordleState = shaken,
                    clueWordles = it.clueWordles + (clueKey to shaken),
                    toastEvent = ToastEvent(
                        id = ++toastSeq,
                        message = "Not in word list",
                        isWarning = true
                    )
                )
            }
            return false
        }
        val feedback = WordleEvaluator.evaluateGuess(guessStr, targetWord)
        val newGuesses = w.guesses + WordGuess(guessStr, feedback)
        val solved = feedback.all { it == LetterFeedback.CORRECT }
        val newStatus = when {
            solved -> WordleStatus.WON
            newGuesses.size >= w.maxAttempts -> WordleStatus.LOST
            else -> WordleStatus.PLAYING
        }
        val updatedWordle = w.copy(
            guesses = newGuesses,
            currentGuess = "",
            status = newStatus,
            unlockedCrossword = newStatus != WordleStatus.PLAYING,
            flipRowIndex = newGuesses.lastIndex,
            flipTriggerId = ++wordleFlipSeq
        )
        saveClueWordleState(state.puzzle.id, clueKey, updatedWordle, targetWord)
        val toastMsg = when (newStatus) {
            WordleStatus.WON -> "Clue $clueKey unlocked: \"$targetWord\" (${newGuesses.size}/6)!"
            WordleStatus.LOST -> "Clue $clueKey word was \"$targetWord\""
            WordleStatus.PLAYING -> null
        }
        _uiState.update {
            it.copy(
                wordleState = updatedWordle,
                clueWordles = it.clueWordles + (clueKey to updatedWordle),
                toastEvent = toastMsg?.let { m ->
                    ToastEvent(id = ++toastSeq, message = m, isWarning = newStatus == WordleStatus.LOST)
                }
            )
        }
        return solved
    }

    fun retryWordle() {
        val state = _uiState.value
        val clueKey = state.activeWordleClueKey ?: return
        val targetWord = state.puzzle.wordleWordForClue(clueKey) ?: return
        val fresh = WordleState()
        saveClueWordleState(state.puzzle.id, clueKey, fresh, targetWord)
        _uiState.update {
            it.copy(
                wordleState = fresh,
                clueWordles = it.clueWordles + (clueKey to fresh)
            )
        }
    }

    fun proceedToCrossword() {
        val state = _uiState.value
        val clueKey = state.activeWordleClueKey ?: return
        val clue = state.puzzle.getClue(clueKey) ?: run {
            _uiState.update { it.copy(activeWordleClueKey = null) }
            return
        }
        val targetWord = state.puzzle.wordleWordForClue(clueKey) ?: ""
        val current = state.clueWordles[clueKey] ?: state.wordleState
        val unlockedWordle = current.copy(unlockedCrossword = true, flipTriggerId = 0)
        if (targetWord.isNotBlank()) {
            saveClueWordleState(state.puzzle.id, clueKey, unlockedWordle, targetWord)
        }
        val focusCell = clue.cells.firstOrNull { it !in state.lockedCells } ?: clue.cells.first()
        _uiState.update {
            it.copy(
                wordleState = unlockedWordle,
                clueWordles = it.clueWordles + (clueKey to unlockedWordle),
                activeWordleClueKey = null,
                selectedCell = focusCell,
                activeDirection = clue.direction
            )
        }
    }

    fun setWordleRecapVisible(visible: Boolean) {
        _uiState.update { it.copy(showWordleRecapDialog = visible) }
    }

    private fun saveClueWordleState(puzzleId: Int, wordKey: String, state: WordleState, targetWord: String) {
        val prefs = wordlePrefs ?: return
        val arr = JSONArray()
        for (g in state.guesses) {
            val fbArr = JSONArray()
            g.feedback.forEach { fbArr.put(it.name) }
            arr.put(JSONObject().put("g", g.guess).put("f", fbArr))
        }
        val obj = JSONObject()
            .put("target", targetWord.uppercase())
            .put("guesses", arr)
            .put("status", state.status.name)
            .put("unlocked", state.unlockedCrossword)
        prefs.edit().putString("clue_w_${puzzleId}_$wordKey", obj.toString()).apply()
    }

    private fun loadAllClueWordles(puzzle: PuzzleDefinition): Map<String, WordleState> {
        val prefs = wordlePrefs ?: return emptyMap()
        val result = mutableMapOf<String, WordleState>()
        for (clue in puzzle.clues) {
            val expected = puzzle.wordleWordForClue(clue.wordKey) ?: continue
            val raw = prefs.getString("clue_w_${puzzle.id}_${clue.wordKey}", null) ?: continue
            try {
                val obj = JSONObject(raw)
                val savedTarget = obj.optString("target", "").uppercase()
                if (savedTarget != expected) continue
                val arr = obj.optJSONArray("guesses") ?: JSONArray()
                val guesses = mutableListOf<WordGuess>()
                for (i in 0 until arr.length()) {
                    val gObj = arr.getJSONObject(i)
                    val fbArr = gObj.optJSONArray("f") ?: JSONArray()
                    val fb = List(fbArr.length()) { idx ->
                        runCatching { LetterFeedback.valueOf(fbArr.getString(idx)) }
                            .getOrDefault(LetterFeedback.ABSENT)
                    }
                    guesses.add(WordGuess(gObj.getString("g"), fb))
                }
                val st = runCatching { WordleStatus.valueOf(obj.optString("status", "PLAYING")) }
                    .getOrDefault(WordleStatus.PLAYING)
                result[clue.wordKey] = WordleState(
                    guesses = guesses,
                    status = st,
                    unlockedCrossword = obj.optBoolean("unlocked", false)
                )
            } catch (e: Exception) {
                Log.w(TAG, "Failed to parse clue wordle for ${puzzle.id}/${clue.wordKey}", e)
            }
        }
        return result
    }

    private fun loadWordleState(puzzleId: Int, expectedTargetWord: String): WordleState? = null

    private fun clearWordleState(puzzleId: Int) {
        val prefs = wordlePrefs ?: return
        val editor = prefs.edit().remove("wordle_puzzle_$puzzleId")
        val prefix = "clue_w_${puzzleId}_"
        for (key in prefs.all.keys) {
            if (key.startsWith(prefix)) editor.remove(key)
        }
        editor.apply()
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(darkTheme = !it.darkTheme) }
        }
    }

    fun toggleZenMode() {
        viewModelScope.launch {
            val next = !_uiState.value.prefs.zenMode
            repository.updatePreferences { it.copy(zenMode = next) }
            if (_uiState.value.status == PuzzleStatus.IN_PROGRESS && (_uiState.value.checksUsed == 0 || next)) {
                _uiState.update { it.copy(isZenSession = next) }
                persistCurrentState()
            }
        }
    }

    fun toggleHaptics() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(hapticsEnabled = !it.hapticsEnabled) }
        }
    }

    fun dismissTutorial() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(hasSeenTutorial = true) }
        }
        _uiState.update { it.copy(showTutorialDialog = false) }
    }

    fun openTutorial() {
        _uiState.update { it.copy(showTutorialDialog = true) }
    }

    fun setStatsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showStatsDialog = visible) }
    }

    fun setSettingsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = visible) }
    }

    fun setResultDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showResultDialog = visible) }
    }

    fun finishPenguinAnimation() {
        _uiState.update { state ->
            if (state.penguinAnimationMode == null) state
            else state.copy(
                penguinAnimationMode = null,
                showResultDialog = state.status != PuzzleStatus.IN_PROGRESS
            )
        }
    }

    fun replayPenguinAnimation() {
        _uiState.update { state ->
            if (state.status == PuzzleStatus.IN_PROGRESS) state
            else state.copy(
                showResultDialog = false,
                penguinAnimationMode = if (state.status == PuzzleStatus.WON) {
                    GriddleAnimationMode.WIN
                } else {
                    GriddleAnimationMode.LOSS
                },
                penguinAnimationSeq = state.penguinAnimationSeq + 1
            )
        }
    }

    fun setAllCluesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showAllCluesSheet = visible) }
    }

    fun setGiveUpDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showGiveUpDialog = visible) }
    }

    fun setChangeNameDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showChangeNameDialog = visible, nameError = null) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastEvent = null) }
    }

    fun showToast(message: String, isWarning: Boolean = false) {
        _uiState.update {
            it.copy(toastEvent = ToastEvent(id = ++toastSeq, message = message, isWarning = isWarning))
        }
    }

    fun buildShareText(): String {
        val state = _uiState.value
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
        return "#${state.puzzle.id}\n$score pts"
    }

    private fun moveToNextUnsolvedClue() {
        val state = _uiState.value
        val active = state.activeClue ?: return
        val next = findNextUnsolvedClue(state.puzzle, active, state.lockedCells) ?: return
        selectClue(next)
    }

    private fun findNextUnsolvedClue(
        puzzle: PuzzleDefinition,
        fromClue: PuzzleClue,
        locked: Set<CellKey>
    ): PuzzleClue? {
        val clues = puzzle.clues
        val idx = clues.indexOfFirst { it.wordKey == fromClue.wordKey }.coerceAtLeast(0)
        for (offset in 1..clues.size) {
            val candidate = clues[(idx + offset) % clues.size]
            if (candidate.cells.any { it !in locked }) return candidate
        }
        return null
    }

    private fun persistCurrentState(completedAtOverride: Long? = null) {
        val state = _uiState.value
        if (!state.isLoaded) return
        val snapshot = SavedPuzzleState(
            puzzleId = state.puzzle.id,
            gridLetters = state.gridLetters,
            lockedCells = state.lockedCells,
            wordHistories = state.wordHistories,
            checksUsed = state.checksUsed,
            hintsUsed = 0,
            elapsedSeconds = state.elapsedSeconds,
            status = state.status,
            completedAtEpochMs = completedAtOverride ?: if (state.status != PuzzleStatus.IN_PROGRESS) {
                state.allProgress[state.puzzle.id]?.completedAtEpochMs ?: System.currentTimeMillis()
            } else 0L,
            isZenSession = state.isZenSession
        )
        viewModelScope.launch {
            repository.saveProgress(snapshot)
        }
    }

    companion object {
        const val ANONYMOUS_PLAYER_NAME = "anonymous"
        private const val TAG = "GridleVM"
    }
}
