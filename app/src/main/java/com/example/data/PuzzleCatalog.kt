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
                1 to "Part of a tennis _____",
                4 to "Very _____ expression",
                6 to "Tool for drawing straight _____",
                7 to "_____ sound that wakes you up",
                8 to "Furniture you _____ on"
            ),
            downClues = mapOf(
                1 to "Bowl of _____ lettuce and veggies",
                2 to "At any _____ at all",
                3 to "A college _____ or semester",
                4 to "Take _____ with your hand",
                5 to "A _____ to follow"
            ),
            clueWordleWords = mapOf("1A" to "MATCH", "4A" to "STERN", "6A" to "LINES", "7A" to "CLOCK", "8A" to "SLEEP", "1D" to "FRESH", "2D" to "POINT", "3D" to "CLASS", "4D" to "QUICK", "5D" to "GUIDE")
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
                1 to "Standard _____ on a golf hole",
                4 to "Projectile _____ from a bow",
                6 to "Mischievous _____",
                7 to "_____ onto a horse",
                8 to "Gave _____ to"
            ),
            downClues = mapOf(
                1 to "_____ that settles a case",
                2 to "_____ over a disagreement",
                3 to "_____ like a ring or coin",
                4 to "Where a _____ sleeve goes",
                5 to "Soaked from the _____"
            ),
            clueWordleWords = mapOf("1A" to "SCORE", "4A" to "FIRED", "6A" to "THIEF", "7A" to "CLIMB", "8A" to "LUNCH", "1D" to "FACTS", "2D" to "FIGHT", "3D" to "SHAPE", "4D" to "SHIRT", "5D" to "STORM")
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
                1 to "Toothed shop _____, or caught sight of",
                4 to "Prideful savanna _____",
                7 to "Confess the _____",
                8 to "_____ after a truce",
                9 to "_____ out of the box"
            ),
            downClues = mapOf(
                1 to "High-five _____",
                2 to "Trusted right-hand _____",
                3 to "_____ heroine",
                5 to "Warm and _____",
                6 to "Slow-simmered comfort _____"
            ),
            clueWordleWords = mapOf("1A" to "BLADE", "4A" to "BEAST", "7A" to "TRUTH", "8A" to "QUIET", "9A" to "FRESH", "1D" to "SOUND", "2D" to "AGENT", "3D" to "ADULT", "5D" to "SWEET", "6D" to "BROTH")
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
                1 to "Balloon burst or _____ drink",
                4 to "Run for skiers, or a line's _____",
                6 to "Bath _____ thrown in when conceding",
                7 to "Highlighted date on a _____",
                8 to "Rate connector, as in _____ hour"
            ),
            downClues = mapOf(
                1 to "Grid _____ or math exponent",
                2 to "_____ for business",
                3 to "Bombard with _____ balls",
                4 to "One _____ unit on a staircase",
                5 to "Zero, on a tennis _____"
            ),
            clueWordleWords = mapOf("1A" to "FIZZY", "4A" to "ANGLE", "6A" to "CLOTH", "7A" to "CHART", "8A" to "MILES", "1D" to "FORCE", "2D" to "READY", "3D" to "SNOWY", "4D" to "STAIR", "5D" to "COURT")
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
                1 to "Council senior, or _____ bush",
                5 to "Angler's spool, or lively _____",
                6 to "Curtain-call plea to perform _____",
                8 to "Harmony _____ below soprano",
                9 to "Hem, as a pair of _____"
            ),
            downClues = mapOf(
                1 to "Pitcher's key stat, or an _____",
                2 to "_____ of any statute",
                3 to "Handed out a _____ hand",
                4 to "Inner-circle _____ group",
                7 to "Paired negative _____"
            ),
            clueWordleWords = mapOf("1A" to "BERRY", "5A" to "DANCE", "6A" to "TWICE", "8A" to "VOICE", "9A" to "PANTS", "1D" to "EPOCH", "2D" to "CLEAR", "3D" to "FRESH", "4D" to "UPPER", "7D" to "TERMS")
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
                1 to "Mischievous folklore _____",
                4 to "_____ chord lineup, maybe",
                5 to "Curator's edge around a _____",
                6 to "Calm, unfussed _____",
                7 to "_____ center of a hurricane"
            ),
            downClues = mapOf(
                1 to "_____ from the record",
                2 to "_____ note in a gimlet",
                3 to "Storybook _____",
                4 to "Waiter's flat _____",
                5 to "Flat service _____"
            ),
            clueWordleWords = mapOf("1A" to "FAIRY", "4A" to "THREE", "5A" to "PHOTO", "6A" to "GRACE", "7A" to "STILL", "1D" to "CLEAR", "2D" to "ZESTY", "3D" to "RIVAL", "4D" to "PLATE", "5D" to "PRICE")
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
                1 to "Dormant flower on a _____",
                4 to "Aria _____, or a web browser",
                7 to "Driven by _____ fusion",
                8 to "Winding _____, or plumber's tool",
                9 to "Roll-call nod in _____ halls"
            ),
            downClues = mapOf(
                1 to "_____ stage hurdle, to gamers",
                2 to "Preposition opening a _____",
                3 to "Airport _____ board dread",
                5 to "Pitch angle, or _____ sweep",
                6 to "Length times _____"
            ),
            clueWordleWords = mapOf("1A" to "PLANT", "4A" to "HOUSE", "7A" to "SUNNY", "8A" to "COILS", "9A" to "STONE", "1D" to "FINAL", "2D" to "FABLE", "3D" to "PLANE", "5D" to "LEAFY", "6D" to "WIDTH")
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
                1 to "Cooling office _____",
                4 to "Person who flies a _____",
                6 to "_____ together as one team",
                7 to "Already occupied, like a _____",
                8 to "Showed the _____ forward"
            ),
            downClues = mapOf(
                1 to "Last _____ of a championship",
                2 to "Sharing the same _____",
                3 to "_____ down as a reminder",
                4 to "_____ something gently down",
                5 to "Number of fingers on two _____"
            ),
            clueWordleWords = mapOf("1A" to "BLADE", "4A" to "PLANE", "6A" to "MERGE", "7A" to "CHAIR", "8A" to "TRAIL", "1D" to "ROUND", "2D" to "TRAIT", "3D" to "WROTE", "4D" to "PLACE", "5D" to "HANDS")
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
                1 to "Classic _____ and chips catch",
                4 to "Tall landmark like Big Ben's _____",
                6 to "Small unit of weight (1/16 _____)",
                7 to "Ask earnestly in _____",
                8 to "No longer _____ or damp"
            ),
            downClues = mapOf(
                1 to "_____ have been able to",
                2 to "Person holding the deed or _____",
                3 to "Slow _____ over time",
                4 to "Highest _____ or spinning toy",
                5 to "_____ of a ripe strawberry"
            ),
            clueWordleWords = mapOf("1A" to "FRIED", "4A" to "CLOCK", "6A" to "POUND", "7A" to "COURT", "8A" to "MOIST", "1D" to "MIGHT", "2D" to "TITLE", "3D" to "WASTE", "4D" to "POINT", "5D" to "COLOR")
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
                1 to "Bridge or rainbow _____",
                4 to "_____ heroine of a tale",
                6 to "Deep salty _____ on the coast",
                8 to "Strong opposite of _____",
                9 to "Shook _____ for the first time"
            ),
            downClues = mapOf(
                1 to "Many _____ in the past",
                2 to "Decadent, like dark _____",
                3 to "_____ layer at the top of milk",
                5 to "Missing the _____ bus",
                7 to "What remains after _____"
            ),
            clueWordleWords = mapOf("1A" to "SWEEP", "4A" to "YOUNG", "6A" to "WATER", "8A" to "ADORE", "9A" to "HANDS", "1D" to "YEARS", "2D" to "FUDGE", "3D" to "SWEET", "5D" to "EARLY", "7D" to "TAXES")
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
                1 to "Flushed with _____ clouds, mood-wise",
                5 to "Fix for a complaint, or preserve _____",
                6 to "Inherited from your _____",
                8 to "Audible _____ of relief",
                9 to "Wishing-well _____ toss"
            ),
            downClues = mapOf(
                1 to "Part of a _____ bill",
                2 to "Hospital _____ mainstay",
                3 to "Streak in cut _____",
                4 to "Stretch on the _____",
                7 to "_____ possessive, to Shakespeare"
            ),
            clueWordleWords = mapOf("1A" to "STORM", "5A" to "MEATS", "6A" to "GENES", "8A" to "SOUND", "9A" to "COINS", "1D" to "STAGE", "2D" to "WARDS", "3D" to "WOODS", "4D" to "CROWN", "7D" to "OLDEN")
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
                1 to "Keep it open for the _____",
                4 to "Meet head-on, or _____ front",
                5 to "_____ from the clipboard",
                6 to "Liberal _____ major",
                7 to "_____-sized, in Scotland"
            ),
            downClues = mapOf(
                1 to "Knack for picking good _____",
                2 to "Statute entries, or curtain _____",
                3 to "_____ architect",
                4 to "Rider's _____",
                5 to "Velvet _____ rival on a cat"
            ),
            clueWordleWords = mapOf("1A" to "DRINK", "4A" to "CLOCK", "5A" to "STICK", "6A" to "STUDY", "7A" to "SMALL", "1D" to "STYLE", "2D" to "PLAYS", "3D" to "HONEY", "4D" to "TRAIN", "5D" to "GLOVE")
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
                1 to "Slight tilt, or _____ on the check",
                4 to "Raw seams beneath the _____",
                6 to "_____ issue stamped on the masthead",
                8 to "_____ line at the end of a piece",
                9 to "Do-over _____ in tennis"
            ),
            downClues = mapOf(
                1 to "Wee one, or _____ tally",
                2 to "_____ flat, or pump at the gym",
                3 to "_____ crank driver, or sustain bar",
                5 to "Dead ringer, totally _____",
                7 to "_____ so"
            ),
            clueWordleWords = mapOf("1A" to "EXTRA", "4A" to "MINES", "6A" to "DAILY", "8A" to "TITLE", "9A" to "SERVE", "1D" to "QUICK", "2D" to "PRESS", "3D" to "BIKES", "5D" to "MATCH", "7D" to "STILL")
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
                1 to "Fine _____ that needs no loom",
                4 to "Backbone of a bid; idiomatically _____",
                6 to "Still showing a steady _____",
                7 to "Given to _____ observance",
                8 to "_____ digit before two"
            ),
            downClues = mapOf(
                1 to "Tall _____ volume of loose leaves",
                2 to "_____ pact, or set combine",
                3 to "Skits, songs, and spotlight _____",
                4 to "Projection on flat _____",
                5 to "_____ carried"
            ),
            clueWordleWords = mapOf("1A" to "COATS", "4A" to "TALKS", "6A" to "PULSE", "7A" to "FAITH", "8A" to "FIRST", "1D" to "BOUND", "2D" to "JOINT", "3D" to "STAGE", "4D" to "PAPER", "5D" to "VOTES")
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
