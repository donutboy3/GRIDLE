package com.example.data

import com.example.data.model.PuzzleDefinition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Beta single-puzzle catalog.
 * During beta testing, we keep a single fresh, verified 5×5 Mini Crossword and regenerate
 * a new puzzle (incrementing `id`) on each change so every part of the game can be tested cleanly.
 *
 * Every clue contains a load-bearing, essential 5-letter Wordle keyword (`_____`) that must be
 * solved or understood to unlock the hint for that crossword answer.
 *
 * Launch epoch: Monday, December 14, 2026 (dayOffset = 0).
 */
object PuzzleCatalog {

    private const val LAUNCH_YEAR = 2026
    private const val LAUNCH_MONTH = Calendar.DECEMBER // 0-indexed
    private const val LAUNCH_DAY = 14 // Monday

    val puzzles: List<PuzzleDefinition> = listOf(
        // Beta #20 — Single regenerated test puzzle featuring the CrossCheck hockey penguin
        // A={1:WHO, 4:SHOW, 5:SPOON, 6:KELP, 7:ICE} | D={1:WHOLE, 2:HOOP, 3:OWN, 4:SPEC, 5:SKI}
        PuzzleDefinition(
            id = 20,
            title = "Beta Test #20",
            editionTag = "Beta #20",
            difficulty = "Beta Test",
            difficultyLevel = 4,
            dayOfWeekName = "Wednesday",
            dayOffsetFromLaunch = 0,
            gridRows = listOf(
                "##WHO",
                "#SHOW",
                "SPOON",
                "KELP#",
                "ICE##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "SHEET",
            acrossClues = mapOf(
                1 to "Question word about a _____",
                4 to "Stage performance or TV _____",
                5 to "Utensil built for sipping _____",
                6 to "Tall seaweed waving in the _____",
                7 to "Frozen water on a hockey _____"
            ),
            downClues = mapOf(
                1 to "Every piece, not just a _____",
                2 to "Target ring where players _____",
                3 to "Belong to you, not _____",
                4 to "Short form of a tech _____",
                5 to "Glide fast down a snowy _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "GUEST",
                "4A" to "DRAMA",
                "5A" to "BROTH",
                "6A" to "OCEAN",
                "7A" to "SHEET",
                "1D" to "SLICE",
                "2D" to "SHOOT",
                "3D" to "OTHER",
                "4D" to "BRIEF",
                "5D" to "SLOPE"
            )
        )
    )

    private fun launchCalendar(): Calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, LAUNCH_YEAR)
        set(Calendar.MONTH, LAUNCH_MONTH)
        set(Calendar.DAY_OF_MONTH, LAUNCH_DAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private fun midnightCalendar(source: Calendar = Calendar.getInstance()): Calendar =
        (source.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    /** Exact whole-day offset from launch epoch (Mon, Dec 14, 2026) in local timezone. */
    fun daysSinceLaunch(now: Calendar = Calendar.getInstance()): Int {
        val start = launchCalendar()
        val today = midnightCalendar(now)
        val diffMs = today.timeInMillis - start.timeInMillis
        val dayMs = 24L * 60L * 60L * 1000L
        // Round to absorb DST 23/25-hour transitions cleanly
        return Math.round(diffMs.toDouble() / dayMs.toDouble()).toInt()
    }

    /** Returns true if the puzzle has reached its 1-per-day release date. */
    fun isPublished(puzzle: PuzzleDefinition, todayOffset: Int = daysSinceLaunch()): Boolean {
        return puzzle.dayOffsetFromLaunch <= todayOffset
    }

    /** Returns all puzzles released up through today. */
    fun publishedPuzzles(todayOffset: Int = daysSinceLaunch()): List<PuzzleDefinition> {
        val unlocked = puzzles.filter { isPublished(it, todayOffset) }
        return if (unlocked.isEmpty()) listOf(getTodayPuzzle(todayOffset)) else unlocked
    }

    /** Returns today's scheduled daily puzzle (Monday=Lv1 .. Sunday=Lv7). */
    fun getTodayPuzzle(todayOffset: Int = daysSinceLaunch()): PuzzleDefinition {
        val mod = ((todayOffset % puzzles.size) + puzzles.size) % puzzles.size
        return puzzles[mod]
    }

    /** Formats a puzzle's publish date, e.g. "Mon, Dec 21". */
    fun formatPublishDate(puzzle: PuzzleDefinition): String {
        val cal = launchCalendar().apply {
            add(Calendar.DAY_OF_MONTH, puzzle.dayOffsetFromLaunch)
        }
        return SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.time)
    }

    /** Label for the 7 weekday difficulty tiers (1 = Monday easiest .. 7 = Sunday hardest). */
    fun tierDescription(level: Int): String = when (level) {
        1 -> "Easiest"
        2 -> "Easy"
        3 -> "Gentle"
        4 -> "Moderate"
        5 -> "Tricky"
        6 -> "Tough"
        7 -> "Hardest"
        else -> "Daily"
    }

    /** 0-based week index (Mon–Sun) from launch epoch. */
    fun weekIndexForPuzzle(puzzle: PuzzleDefinition): Int =
        (puzzle.dayOffsetFromLaunch / 7).coerceAtLeast(0)

    /** 0-based current published week index. */
    fun currentWeekIndex(todayOffset: Int = daysSinceLaunch()): Int {
        val raw = (todayOffset / 7).coerceAtLeast(0)
        val maxKnown = puzzles.maxOfOrNull { weekIndexForPuzzle(it) } ?: 0
        return raw.coerceAtMost(maxKnown)
    }

    /** Formats a week's Mon–Sun date span, e.g. "Dec 21 – Dec 27". */
    fun formatWeekRange(weekIndex: Int): String {
        val fmt = SimpleDateFormat("MMM d", Locale.getDefault())
        val start = launchCalendar().apply { add(Calendar.DAY_OF_MONTH, weekIndex * 7) }
        val end = launchCalendar().apply { add(Calendar.DAY_OF_MONTH, weekIndex * 7 + 6) }
        return "${fmt.format(start.time)} – ${fmt.format(end.time)}"
    }

    val defaultPuzzleId: Int
        get() = getTodayPuzzle().id

    fun getPuzzleById(id: Int): PuzzleDefinition =
        puzzles.firstOrNull { it.id == id } ?: getTodayPuzzle()
}
