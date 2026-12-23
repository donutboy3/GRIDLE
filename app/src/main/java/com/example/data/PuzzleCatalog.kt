package com.example.data

import com.example.data.model.PuzzleDefinition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * 14 mathematically verified, zero-duplicate-word asymmetric 5×5 Mini Crosswords arranged across
 * 2 complete Monday–Sunday weeks (one puzzle published per day).
 *
 * Difficulty strictly escalates across 7 levels:
 *   Level 1 = Monday (Easiest)  ->  Level 7 = Sunday (Hardest)
 *
 * Launch epoch: Monday, December 14, 2026 (dayOffset = 0).
 */
object PuzzleCatalog {

    private const val LAUNCH_YEAR = 2026
    private const val LAUNCH_MONTH = Calendar.DECEMBER // 0-indexed
    private const val LAUNCH_DAY = 14 // Monday

    val puzzles: List<PuzzleDefinition> = listOf(
        // ============================================================
        // WEEK 1 (Mon Dec 14 – Sun Dec 20, 2026)
        // ============================================================

        // #1 — Monday (Level 1: Easiest)
        // A={1:SET, 4:GRAVE, 6:RULER, 7:ALARM, 8:BED} | D={1:SALAD, 2:EVER, 3:TERM, 4:GRAB, 5:RULE}
        PuzzleDefinition(
            id = 1,
            title = "Quiet Hours",
            editionTag = "Mon · Lv 1",
            difficulty = "Level 1",
            difficultyLevel = 1,
            dayOfWeekName = "Monday",
            dayOffsetFromLaunch = 0,
            gridRows = listOf(
                "##SET",
                "GRAVE",
                "RULER",
                "ALARM",
                "BED##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "SCALE",
            acrossClues = mapOf(
                1 to "Part of a tennis match",
                4 to "Very serious expression",
                6 to "Tool for drawing straight lines",
                7 to "Clock sound that wakes you up",
                8 to "Furniture you sleep on"
            ),
            downClues = mapOf(
                1 to "Bowl of fresh lettuce and veggies",
                2 to "At any time at all",
                3 to "School semester",
                4 to "Take quickly with your hand",
                5 to "A guideline to follow"
            )
        ),

        // #2 — Tuesday (Level 2)
        // A={1:PAR, 4:ARROW, 6:ROGUE, 7:MOUNT, 8:FED} | D={1:PROOF, 2:ARGUE, 3:ROUND, 4:ARM, 5:WET}
        PuzzleDefinition(
            id = 2,
            title = "Robin Hood",
            editionTag = "Tue · Lv 2",
            difficulty = "Level 2",
            difficultyLevel = 2,
            dayOfWeekName = "Tuesday",
            dayOffsetFromLaunch = 1,
            gridRows = listOf(
                "#PAR#",
                "ARROW",
                "ROGUE",
                "MOUNT",
                "#FED#"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "THIEF",
            acrossClues = mapOf(
                1 to "Standard score on a golf hole",
                4 to "Projectile shot from a bow",
                6 to "Mischievous rule-breaker",
                7 to "Climb onto a horse",
                8 to "Gave dinner to"
            ),
            downClues = mapOf(
                1 to "Evidence that settles a case",
                2 to "Debate a disagreement",
                3 to "Shaped like a ring or coin",
                4 to "Where a shirt sleeve goes",
                5 to "Soaked from the rain"
            )
        ),

        // #3 — Wednesday (Level 3)
        // A={1:SAW, 4:LIONS, 7:ADMIT, 8:PEACE, 9:NEW} | D={1:SLAP, 2:AIDE, 3:WOMAN, 5:NICE, 6:STEW}
        PuzzleDefinition(
            id = 3,
            title = "Safari Dusk",
            editionTag = "Wed · Lv 3",
            difficulty = "Level 3",
            difficultyLevel = 3,
            dayOfWeekName = "Wednesday",
            dayOffsetFromLaunch = 2,
            gridRows = listOf(
                "SAW##",
                "LIONS",
                "ADMIT",
                "PEACE",
                "##NEW"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "ALLOW",
            acrossClues = mapOf(
                1 to "Toothed shop blade, or caught sight of",
                4 to "Prideful savanna cats",
                7 to "Confess to a slip-up",
                8 to "Quiet after a truce",
                9 to "Straight out of the box"
            ),
            downClues = mapOf(
                1 to "High-five sound",
                2 to "Right-hand helper",
                3 to "Adult heroine",
                5 to "Warm and courteous",
                6 to "Slow-simmered comfort bowl"
            )
        ),

        // #4 — Thursday (Level 4)
        // A={1:POP, 4:SLOPE, 6:TOWEL, 7:EVENT, 8:PER} | D={1:POWER, 2:OPEN, 3:PELT, 4:STEP, 5:LOVE}
        PuzzleDefinition(
            id = 4,
            title = "Ski Lodge",
            editionTag = "Thu · Lv 4",
            difficulty = "Level 4",
            difficultyLevel = 4,
            dayOfWeekName = "Thursday",
            dayOffsetFromLaunch = 3,
            gridRows = listOf(
                "##POP",
                "SLOPE",
                "TOWEL",
                "EVENT",
                "PER##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "CLOTH",
            acrossClues = mapOf(
                1 to "Balloon burst or fizzy drink",
                4 to "Run for skiers or line's tilt",
                6 to "What throws in when conceding",
                7 to "Highlighted date on a calendar",
                8 to "Rate connector, as in miles ___ hour"
            ),
            downClues = mapOf(
                1 to "Grid energy or exponent",
                2 to "Ready for business",
                3 to "Bombard with snowballs",
                4 to "One flight unit",
                5 to "Zero, on a tennis court"
            )
        ),

        // #5 — Friday (Level 5)
        // A={1:ELDER, 5:REEL, 6:AGAIN, 8:ALTO, 9:ALTER} | D={1:ERA, 2:LEGAL, 3:DEALT, 4:ELITE, 7:NOR}
        PuzzleDefinition(
            id = 5,
            title = "Encore!",
            editionTag = "Fri · Lv 5",
            difficulty = "Level 5",
            difficultyLevel = 5,
            dayOfWeekName = "Friday",
            dayOffsetFromLaunch = 4,
            gridRows = listOf(
                "ELDER",
                "REEL#",
                "AGAIN",
                "#ALTO",
                "ALTER"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "TWICE",
            acrossClues = mapOf(
                1 to "Council senior — or berry bush",
                5 to "Angler's drum, or lively jig",
                6 to "Curtain-call demand",
                8 to "Harmony line below soprano",
                9 to "Hem, as a cuff"
            ),
            downClues = mapOf(
                1 to "Pitcher's key stat, or epoch",
                2 to "Clear of any statute",
                3 to "Distributed a fresh hand",
                4 to "Inner-circle best",
                7 to "Negative pair-up"
            )
        ),

        // #6 — Saturday (Level 6)
        // A={1:ELF, 4:TRIO, 5:FRAME, 6:EASE, 7:EYE} | D={1:ERASE, 2:LIME, 3:FOE, 4:TRAY, 5:FEE}
        PuzzleDefinition(
            id = 6,
            title = "Gallery Walk",
            editionTag = "Sat · Lv 6",
            difficulty = "Level 6",
            difficultyLevel = 6,
            dayOfWeekName = "Saturday",
            dayOffsetFromLaunch = 5,
            gridRows = listOf(
                "##ELF",
                "#TRIO",
                "FRAME",
                "EASE#",
                "EYE##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "PHOTO",
            acrossClues = mapOf(
                1 to "Mischievous folklore sprite",
                4 to "Power chord lineup, maybe",
                5 to "Curator's edge, or setup job",
                6 to "Unfussed poise",
                7 to "Still center of the gale"
            ),
            downClues = mapOf(
                1 to "Strike from the record",
                2 to "Key note in a gimlet",
                3 to "Storybook nemesis",
                4 to "Bistro carrier",
                5 to "Flat charge"
            )
        ),

        // #7 — Sunday (Level 7: Hardest) — TODAY (Dec 20, 2026)
        // A={1:BUD, 4:OPERA, 7:SOLAR, 8:SNAKE, 9:YEA} | D={1:BOSS, 2:UPON, 3:DELAY, 5:RAKE, 6:AREA}
        PuzzleDefinition(
            id = 7,
            title = "Matinee",
            editionTag = "Sun · Lv 7",
            difficulty = "Level 7",
            difficultyLevel = 7,
            dayOfWeekName = "Sunday",
            dayOffsetFromLaunch = 6,
            gridRows = listOf(
                "BUD##",
                "OPERA",
                "SOLAR",
                "SNAKE",
                "##YEA"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "SUNNY",
            acrossClues = mapOf(
                1 to "Dormant promise on a bough",
                4 to "Aria venue — or a web browser",
                7 to "Driven by fusion miles away",
                8 to "Winding thread, or plumber's tool",
                9 to "Roll-call nod in marble halls"
            ),
            downClues = mapOf(
                1 to "Final stage hurdle, to gamers",
                2 to "Preposition in many a fable's opener",
                3 to "Concourse board dread",
                5 to "Pitch angle — or autumn sweep",
                6 to "Length times breadth"
            )
        ),

        // ============================================================
        // WEEK 2 (Mon Dec 21 – Sun Dec 27, 2026)
        // ============================================================

        // #8 — Monday (Level 1: Easiest)
        // A={1:FAN, 4:PILOT, 6:UNITE, 7:TAKEN, 8:LED} | D={1:FINAL, 2:ALIKE, 3:NOTED, 4:PUT, 5:TEN}
        PuzzleDefinition(
            id = 8,
            title = "First Flight",
            editionTag = "Mon · Lv 1",
            difficulty = "Level 1",
            difficultyLevel = 1,
            dayOfWeekName = "Monday",
            dayOffsetFromLaunch = 7,
            gridRows = listOf(
                "#FAN#",
                "PILOT",
                "UNITE",
                "TAKEN",
                "#LED#"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "MERGE",
            acrossClues = mapOf(
                1 to "Cooling desk gadget",
                4 to "Person who flies an airplane",
                6 to "Join together as one team",
                7 to "Already occupied, like a chair",
                8 to "Showed the way forward"
            ),
            downClues = mapOf(
                1 to "Last game of a championship",
                2 to "Very much the same",
                3 to "Wrote down as a reminder",
                4 to "Place something gently down",
                5 to "Number of fingers on two hands"
            )
        ),

        // #9 — Tuesday (Level 2) — NEW verified grid!
        // A={1:COD, 4:TOWER, 6:OUNCE, 7:PLEAD, 8:DRY} | D={1:COULD, 2:OWNER, 3:DECAY, 4:TOP, 5:RED}
        PuzzleDefinition(
            id = 9,
            title = "Harbor Table",
            editionTag = "Tue · Lv 2",
            difficulty = "Level 2",
            difficultyLevel = 2,
            dayOfWeekName = "Tuesday",
            dayOffsetFromLaunch = 8,
            gridRows = listOf(
                "#COD#",
                "TOWER",
                "OUNCE",
                "PLEAD",
                "#DRY#"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "POUND",
            acrossClues = mapOf(
                1 to "Classic fish-and-chips catch",
                4 to "Tall landmark like Big Ben",
                6 to "Small unit of weight (1/16 pound)",
                7 to "Ask earnestly in court",
                8 to "No longer damp"
            ),
            downClues = mapOf(
                1 to "Was able to",
                2 to "Person holding the deed or key",
                3 to "Slow breakdown over time",
                4 to "Highest point or spinning toy",
                5 to "Color of a ripe strawberry"
            )
        ),

        // #10 — Wednesday (Level 3)
        // A={1:ARC, 4:GIRL, 6:OCEAN, 8:HATE, 9:MET} | D={1:AGO, 2:RICH, 3:CREAM, 5:LATE, 7:NET}
        PuzzleDefinition(
            id = 10,
            title = "Low Tide",
            editionTag = "Wed · Lv 3",
            difficulty = "Level 3",
            difficultyLevel = 3,
            dayOfWeekName = "Wednesday",
            dayOffsetFromLaunch = 9,
            gridRows = listOf(
                "ARC##",
                "GIRL#",
                "OCEAN",
                "#HATE",
                "##MET"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "WATER",
            acrossClues = mapOf(
                1 to "Rainbow's gentle curve",
                4 to "Young heroine of a tale",
                6 to "Tide-maker on the coast",
                8 to "Strong opposite of adore",
                9 to "Shook hands for the first time"
            ),
            downClues = mapOf(
                1 to "Back in the past",
                2 to "Decadent, like dark fudge",
                3 to "Best layer at the top",
                5 to "Missing the early bus",
                7 to "What remains after taxes"
            )
        ),

        // #11 — Thursday (Level 4)
        // A={1:ANGRY, 5:CURE, 6:TRAIT, 8:SIGH, 9:PENNY} | D={1:ACT, 2:NURSE, 3:GRAIN, 4:REIGN, 7:THY}
        PuzzleDefinition(
            id = 11,
            title = "Rainy Mood",
            editionTag = "Thu · Lv 4",
            difficulty = "Level 4",
            difficultyLevel = 4,
            dayOfWeekName = "Thursday",
            dayOffsetFromLaunch = 10,
            gridRows = listOf(
                "ANGRY",
                "CURE#",
                "TRAIT",
                "#SIGH",
                "PENNY"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "GENES",
            acrossClues = mapOf(
                1 to "Flushed with storm clouds, mood-wise",
                5 to "Fix for a complaint, or preserve meat",
                6 to "Inherited quirk",
                8 to "Audible exhale of relief",
                9 to "Wishing-well toss"
            ),
            downClues = mapOf(
                1 to "Part of a stage bill",
                2 to "Ward mainstay",
                3 to "Streak in cut oak",
                4 to "Stretch on the throne",
                7 to "Bard's possessive"
            )
        ),

        // #12 — Friday (Level 5)
        // A={1:TAB, 4:FACE, 5:PASTE, 6:ARTS, 7:WEE} | D={1:TASTE, 2:ACTS, 3:BEE, 4:FARE, 5:PAW}
        PuzzleDefinition(
            id = 12,
            title = "Studio Desk",
            editionTag = "Fri · Lv 5",
            difficulty = "Level 5",
            difficultyLevel = 5,
            dayOfWeekName = "Friday",
            dayOffsetFromLaunch = 11,
            gridRows = listOf(
                "##TAB",
                "#FACE",
                "PASTE",
                "ARTS#",
                "WEE##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "STICK",
            acrossClues = mapOf(
                1 to "Keep it open, at the bar or browser",
                4 to "Meet head-on, or clock's front",
                5 to "Drop from the clipboard",
                6 to "Liberal ___ major",
                7 to "Pint-sized, in Perthshire"
            ),
            downClues = mapOf(
                1 to "Knack for picking good design",
                2 to "Statute entries, or curtain spans",
                3 to "Hive architect",
                4 to "Rider's toll",
                5 to "Velvet glove's rival on a cat"
            )
        ),

        // #13 — Saturday (Level 6)
        // A={1:TIP, 4:ORES, 6:TODAY, 8:NAME, 9:LET} | D={1:TOT, 2:IRON, 3:PEDAL, 5:SAME, 7:YET}
        PuzzleDefinition(
            id = 13,
            title = "Daily Note",
            editionTag = "Sat · Lv 6",
            difficulty = "Level 6",
            difficultyLevel = 6,
            dayOfWeekName = "Saturday",
            dayOffsetFromLaunch = 12,
            gridRows = listOf(
                "TIP##",
                "ORES#",
                "TODAY",
                "#NAME",
                "##LET"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "DAILY",
            acrossClues = mapOf(
                1 to "Slight tilt, or extra on the check",
                4 to "Raw seams beneath the hill",
                6 to "Issue stamped on the masthead",
                8 to "Credit line",
                9 to "Do-over serve in tennis"
            ),
            downClues = mapOf(
                1 to "Wee one, or quick tally",
                2 to "Press flat — or pump at the gym",
                3 to "Bicycle crank driver, or sustain bar",
                5 to "Dead ringer",
                7 to "Even so"
            )
        ),

        // #14 — Sunday (Level 7: Hardest) — NEW verified grid!
        // A={1:FUR, 4:MONEY, 6:ALIVE, 7:PIOUS, 8:ONE} | D={1:FOLIO, 2:UNION, 3:REVUE, 4:MAP, 5:YES}
        PuzzleDefinition(
            id = 14,
            title = "Stagecraft",
            editionTag = "Sun · Lv 7",
            difficulty = "Level 7",
            difficultyLevel = 7,
            dayOfWeekName = "Sunday",
            dayOffsetFromLaunch = 13,
            gridRows = listOf(
                "#FUR#",
                "MONEY",
                "ALIVE",
                "PIOUS",
                "#ONE#"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "PULSE",
            acrossClues = mapOf(
                1 to "Fine coat that needs no loom",
                4 to "Backbone of a bid, or idiomatically talks",
                6 to "Still humming, as a wire",
                7 to "Given to solemn observance",
                8 to "Lonely prime? No — unit before them"
            ),
            downClues = mapOf(
                1 to "Tall bound volume of loose leaves",
                2 to "Joint pact — or set combine",
                3 to "Skits, songs, and spotlight satire",
                4 to "Projection on flat paper",
                5 to "Motion carried"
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
