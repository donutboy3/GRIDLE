package com.example.game

import com.example.data.model.PuzzleClue
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Tracks when and how cleanly an individual clue was solved during a session.
 */
data class ClueSolveTiming(
    val wordKey: String,
    val length: Int,
    val solvedAtSeconds: Int,
    val clueDurationSeconds: Int,
    val wrongAttempts: Int
)

/**
 * Full breakdown of a player's Gridle puzzle score.
 */
data class ScoreBreakdown(
    val totalScore: Int,
    val diffMultiplier: Double,
    val baseScore: Int,
    val speedBonus: Int,
    val accuracyDelta: Int, // positive flawless bonus or negative wrong-check penalty
    val wordlePenalty: Int, // negative points for each Wordle clue answer used
    val wordlesUsed: Int,
    val clueBonus: Int,     // sum of per-clue difficulty + speed + first-try bonuses
    val clueSpeedBonus: Int,
    val clueCleanCount: Int,
    val streakBonus: Int,
    val zenMultiplier: Double,
    val isPartial: Boolean,
    val hasPerClueData: Boolean
)

/**
 * Transparent, difficulty-scaled scoring engine shared identically between the
 * Android app and standalone web edition.
 *
 * Leaderboard scores omit local-only per-clue timings and streaks so every
 * online Firestore entry produces a fair, deterministic ranking.
 */
object GridleScorer {

    /** Negative points deducted for every Wordle clue answer used. */
    const val WORDLE_CLUE_PENALTY = 100

    fun difficultyMultiplier(difficultyLevel: Int): Double {
        val clamped = difficultyLevel.coerceIn(1, 7)
        return 1.0 + (clamped - 1) * 0.2
    }

    /** Par time in seconds for solving the entire puzzle. */
    fun totalParSeconds(difficultyLevel: Int): Int {
        val clamped = difficultyLevel.coerceIn(1, 7)
        return 90 + (clamped - 1) * 30 // Mon 1:30 .. Sun 4:30
    }

    /** Par time in seconds for answering a single clue based on length & day level. */
    fun clueParSeconds(clueLength: Int, difficultyLevel: Int): Int {
        val clamped = difficultyLevel.coerceIn(1, 7)
        return clueLength * (6 + clamped)
    }

    /**
     * Deterministic leaderboard score calculated strictly from shared Firestore
     * fields so rankings are consistent across Android and Web.
     */
    fun calculateLeaderboardScore(
        difficultyLevel: Int,
        status: String,
        elapsedSeconds: Int,
        checksUsed: Int,
        solvedCells: Int,
        zenMode: Boolean,
        wordlesUsed: Int = 0
    ): Int {
        val puzzleStatus = when (status) {
            "WON" -> PuzzleStatus.WON
            "GAVE_UP" -> PuzzleStatus.GAVE_UP
            else -> PuzzleStatus.LOST
        }
        return calculateBreakdown(
            difficultyLevel = difficultyLevel,
            status = puzzleStatus,
            elapsedSeconds = elapsedSeconds,
            checksUsed = checksUsed,
            solvedCells = solvedCells,
            isZen = zenMode,
            wordlesUsed = wordlesUsed,
            streak = 0,
            clueTimings = emptyMap(),
            clues = emptyList()
        ).totalScore
    }

    fun calculateForPuzzle(
        puzzle: PuzzleDefinition,
        status: PuzzleStatus,
        elapsedSeconds: Int,
        checksUsed: Int,
        solvedCells: Int,
        isZen: Boolean,
        streak: Int,
        clueTimings: Map<String, ClueSolveTiming>,
        wordlesUsed: Int = 0
    ): ScoreBreakdown = calculateBreakdown(
        difficultyLevel = puzzle.difficultyLevel,
        status = status,
        elapsedSeconds = elapsedSeconds,
        checksUsed = checksUsed,
        solvedCells = solvedCells,
        isZen = isZen,
        wordlesUsed = wordlesUsed,
        streak = streak,
        clueTimings = clueTimings,
        clues = puzzle.clues
    )

    private fun calculateBreakdown(
        difficultyLevel: Int,
        status: PuzzleStatus,
        elapsedSeconds: Int,
        checksUsed: Int,
        solvedCells: Int,
        isZen: Boolean,
        wordlesUsed: Int,
        streak: Int,
        clueTimings: Map<String, ClueSolveTiming>,
        clues: List<PuzzleClue>
    ): ScoreBreakdown {
        val diffMult = difficultyMultiplier(difficultyLevel)
        val safeElapsed = elapsedSeconds.coerceAtLeast(0)
        val safeChecks = checksUsed.coerceAtLeast(0)
        val safeWordles = wordlesUsed.coerceAtLeast(0)
        val wordlePenalty = -safeWordles * WORDLE_CLUE_PENALTY
        val zenMult = if (isZen) 0.75 else 1.0

        if (status != PuzzleStatus.WON) {
            val basePartial = (solvedCells.coerceAtLeast(0) * 15 * diffMult).roundToInt()
            val partial = max(0, ((basePartial + wordlePenalty) * zenMult).roundToInt())
            return ScoreBreakdown(
                totalScore = partial,
                diffMultiplier = diffMult,
                baseScore = basePartial,
                speedBonus = 0,
                accuracyDelta = 0,
                wordlePenalty = wordlePenalty,
                wordlesUsed = safeWordles,
                clueBonus = 0,
                clueSpeedBonus = 0,
                clueCleanCount = 0,
                streakBonus = 0,
                zenMultiplier = zenMult,
                isPartial = true,
                hasPerClueData = false
            )
        }

        // 1. Base solve points scaled by day difficulty (Mon 1000 .. Sun 2200)
        val baseScore = (1000.0 * diffMult).roundToInt()

        // 2. Total-time speed bonus against difficulty-scaled par time
        val parTotal = totalParSeconds(difficultyLevel).toDouble()
        val speedBonus = when {
            safeElapsed <= parTotal -> (400.0 * ((parTotal - safeElapsed) / parTotal) * diffMult).roundToInt()
            safeElapsed <= parTotal * 2.0 -> (120.0 * ((parTotal * 2.0 - safeElapsed) / parTotal) * diffMult).roundToInt()
            else -> 0
        }

        // 3. Wrong-check accuracy bonus / penalty (correct checks are already free)
        val accuracyDelta = if (safeChecks == 0 && !isZen) {
            (300.0 * diffMult).roundToInt()
        } else {
            -safeChecks * (if (isZen) 150 else 200)
        }

        // 4. Individual clue bonuses (length difficulty + first-try accuracy + clue speed)
        val hasPerClue = clueTimings.isNotEmpty()
        var clueAccuracyTotal = 0
        var clueSpeedTotal = 0
        var cleanClues = 0
        if (hasPerClue) {
            val activeClues = if (clues.isNotEmpty()) clues else emptyList()
            for (timing in clueTimings.values) {
                val len = if (timing.length > 0) timing.length
                else activeClues.firstOrNull { it.wordKey == timing.wordKey }?.length ?: 4
                val weight = (len / 4.0) * diffMult
                if (timing.wrongAttempts == 0) {
                    cleanClues++
                    clueAccuracyTotal += (80.0 * weight).roundToInt()
                } else {
                    clueAccuracyTotal += (35.0 * weight).roundToInt()
                }
                val cluePar = clueParSeconds(len, difficultyLevel).toDouble()
                val speedRatio = ((cluePar - timing.clueDurationSeconds.coerceAtLeast(0)) / cluePar)
                    .coerceIn(0.0, 1.0)
                clueSpeedTotal += (40.0 * speedRatio * weight).roundToInt()
            }
        }
        val clueBonus = clueAccuracyTotal + clueSpeedTotal

        // 5. Consistency streak bonus (+25/day up to +250)
        val streakBonus = (streak.coerceIn(0, 10)) * 25

        // 6. Negative points for every Wordle clue answer used (-100 each)
        val rawSum = baseScore + speedBonus + accuracyDelta + clueBonus + streakBonus + wordlePenalty
        val finalScore = max(0, (rawSum * zenMult).roundToInt())

        return ScoreBreakdown(
            totalScore = finalScore,
            diffMultiplier = diffMult,
            baseScore = baseScore,
            speedBonus = speedBonus,
            accuracyDelta = accuracyDelta,
            wordlePenalty = wordlePenalty,
            wordlesUsed = safeWordles,
            clueBonus = clueBonus,
            clueSpeedBonus = clueSpeedTotal,
            clueCleanCount = cleanClues,
            streakBonus = streakBonus,
            zenMultiplier = zenMult,
            isPartial = false,
            hasPerClueData = hasPerClue
        )
    }
}
