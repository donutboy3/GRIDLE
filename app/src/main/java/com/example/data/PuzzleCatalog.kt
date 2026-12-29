package com.example.data

import android.content.Context
import com.example.data.model.PuzzleDefinition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Infinite single-week-at-a-time publishing schedule for Gridle.
 *
 * - Only ONE week (7 puzzles, Monday Lv 1 Easiest -> Sunday Lv 7 Hardest) is published at a time.
 * - Every Sunday at 11:59:00 PM local time, the next upcoming week's 7 puzzles are
 *   deterministically generated and published infinitely via [WeeklyPuzzleGenerator].
 * - Weeks 0–1 (#1–#14) remain curated for historical leaderboard/stats resolution.
 *
 * Launch epoch: Monday, December 14, 2026 (dayOffset = 0).
 */
object PuzzleCatalog {

    private const val LAUNCH_YEAR = 2026
    private const val LAUNCH_MONTH = Calendar.DECEMBER // 0-indexed
    private const val LAUNCH_DAY = 14 // Monday
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    // Shift clock ahead 1 minute so Sunday 23:59:00 rolls straight into the upcoming Monday week.
    private const val ROLLOVER_LEAD_MS = 60L * 1000L
    // Fresh launch reset timestamp (Dec 29, 2026 09:18:43 PST) — clears pre-launch beta stats & leaderboard.
    const val STATS_RESET_EPOCH_MS = 1798564723000L

    fun initialize(context: Context) {
        WeeklyPuzzleGenerator.ensureLoaded(context.applicationContext)
    }

    val puzzles: List<PuzzleDefinition> = listOf(
        // #1 (Mon Lv 1 · Easiest, off=0) — A={1:ADD, 4:SPAR, 5:EMPTY, 6:ROLE, 7:AGE} | D={1:APPLE, 2:DATE, 3:DRY, 4:SMOG, 5:ERA}
        PuzzleDefinition(
            id = 1,
            title = "Fresh Start",
            editionTag = "Mon #1",
            difficulty = "Easiest",
            difficultyLevel = 1,
            dayOfWeekName = "Monday",
            dayOffsetFromLaunch = 0,
            gridRows = listOf(
                "##ADD",
                "#SPAR",
                "EMPTY",
                "ROLE#",
                "AGE##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "CRATE",
            acrossClues = mapOf(
                1 to "Put two numbers together to find their _____",
                4 to "Practice boxing lightly before a big _____",
                5 to "Having nothing left inside a clean _____",
                6 to "Part an actor plays in a _____",
                7 to "Years celebrated at a birthday _____"
            ),
            downClues = mapOf(
                1 to "Crisp orchard fruit packed in a wooden _____",
                2 to "Specific day shown on a planning _____",
                3 to "Free of every last drop of _____",
                4 to "Hazy gray fog hanging over a busy _____",
                5 to "Long stretch of history kicked off by an _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "TOTAL",
                "4A" to "MATCH",
                "5A" to "GLASS",
                "6A" to "MOVIE",
                "7A" to "PARTY",
                "1D" to "CRATE",
                "2D" to "CHART",
                "3D" to "WATER",
                "4D" to "METRO",
                "5D" to "EVENT"
            )
        ),
        // #2 (Tue Lv 2 · Easy, off=1) — A={1:ARC, 4:PLEA, 5:PLAIN, 6:EARN, 7:GYM} | D={1:ALARM, 2:REIN, 3:CAN, 4:PLAY, 5:PEG}
        PuzzleDefinition(
            id = 2,
            title = "Morning Pour",
            editionTag = "Tue #2",
            difficulty = "Easy",
            difficultyLevel = 2,
            dayOfWeekName = "Tuesday",
            dayOffsetFromLaunch = 1,
            gridRows = listOf(
                "##ARC",
                "#PLEA",
                "PLAIN",
                "EARN#",
                "GYM##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "CLOCK",
            acrossClues = mapOf(
                1 to "Curved path traced by a playground _____",
                4 to "Heartfelt request made by a worried _____",
                5 to "Unadorned, like a simple slice of _____",
                6 to "Work hard each week to bring home _____",
                7 to "Fitness room with racks and a weight _____"
            ),
            downClues = mapOf(
                1 to "Loud buzzer ringing beside a bedside _____",
                2 to "Leather strap used to steer a galloping _____",
                3 to "Sealed metal cylinder sitting on a pantry _____",
                4 to "Enjoy a lively board game around a _____",
                5 to "Small wooden hook holding up your _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "SWING",
                "4A" to "CHILD",
                "5A" to "BREAD",
                "6A" to "WAGES",
                "7A" to "BENCH",
                "1D" to "CLOCK",
                "2D" to "HORSE",
                "3D" to "SHELF",
                "4D" to "TABLE",
                "5D" to "COATS"
            )
        ),
        // #3 (Wed Lv 3 · Gentle, off=2) — A={1:HAS, 4:FORE, 5:PLUME, 6:EASY, 7:APE} | D={1:HOUSE, 2:ARMY, 3:SEE, 4:FLAP, 5:PEA}
        PuzzleDefinition(
            id = 3,
            title = "Breezy Midweek",
            editionTag = "Wed #3",
            difficulty = "Gentle",
            difficultyLevel = 3,
            dayOfWeekName = "Wednesday",
            dayOffsetFromLaunch = 2,
            gridRows = listOf(
                "##HAS",
                "#FORE",
                "PLUME",
                "EASY#",
                "APE##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "PORCH",
            acrossClues = mapOf(
                1 to "Owns and wears a shiny _____",
                4 to "Golf warning shouted before a long _____",
                5 to "Tall drifting trail of chimney _____",
                6 to "Simple puzzle solved without a single _____",
                7 to "Strong primate swinging through leafy _____"
            ),
            downClues = mapOf(
                1 to "Cozy home featuring a front _____",
                2 to "Large fighting force led by a _____",
                3 to "Spot something clearly using your _____",
                4 to "Beat a pair of feathered _____",
                5 to "Round green veggie rolling on a _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "WATCH",
                "4A" to "DRIVE",
                "5A" to "SMOKE",
                "6A" to "ERROR",
                "7A" to "TREES",
                "1D" to "PORCH",
                "2D" to "MAJOR",
                "3D" to "SIGHT",
                "4D" to "WINGS",
                "5D" to "PLATE"
            )
        ),
        // #4 (Thu Lv 4 · Moderate, off=3) — A={1:SEA, 4:STAR, 5:WHOSE, 6:HINT, 7:ONE} | D={1:STONE, 2:EAST, 3:ARE, 4:SHIN, 5:WHO}
        PuzzleDefinition(
            id = 4,
            title = "Tide & Stone",
            editionTag = "Thu #4",
            difficulty = "Moderate",
            difficultyLevel = 4,
            dayOfWeekName = "Thursday",
            dayOffsetFromLaunch = 3,
            gridRows = listOf(
                "##SEA",
                "#STAR",
                "WHOSE",
                "HINT#",
                "ONE##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "TRAIL",
            acrossClues = mapOf(
                1 to "Wide saltwater stretch marked by floating _____",
                4 to "Bright distant light shining in the _____",
                5 to "Word asking which guest left this _____",
                6 to "Subtle nudge helping a stalled _____",
                7 to "Lonely number counted in a single _____"
            ),
            downClues = mapOf(
                1 to "Weathered gray pebble beside a winding _____",
                2 to "Direction where dawn lights up the _____",
                3 to "Form of \"to be\" paired with a plural _____",
                4 to "Lower front leg protected by a _____",
                5 to "Word asking which visitor rang the _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "BUOYS",
                "4A" to "NIGHT",
                "5A" to "SCARF",
                "6A" to "GUESS",
                "7A" to "SLICE",
                "1D" to "TRAIL",
                "2D" to "COAST",
                "3D" to "GROUP",
                "4D" to "GUARD",
                "5D" to "CHIME"
            )
        ),
        // #5 (Fri Lv 5 · Tricky, off=4) — A={1:TWO, 4:ORAL, 5:GRAND, 6:ACID, 7:PAL} | D={1:TRAIL, 2:WAND, 3:OLD, 4:ORCA, 5:GAP}
        PuzzleDefinition(
            id = 5,
            title = "Grand Trail",
            editionTag = "Fri #5",
            difficulty = "Tricky",
            difficultyLevel = 5,
            dayOfWeekName = "Friday",
            dayOffsetFromLaunch = 4,
            gridRows = listOf(
                "##TWO",
                "#ORAL",
                "GRAND",
                "ACID#",
                "PAL##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "RIDGE",
            acrossClues = mapOf(
                1 to "Matching pair of socks folded into a _____",
                4 to "Spoken test taken without a written _____",
                5 to "Sweeping lobby befitting a luxury _____",
                6 to "Sour compound behind a lemon's sharp _____",
                7 to "Trusted companion throughout a long _____"
            ),
            downClues = mapOf(
                1 to "Narrow dirt path winding along a high _____",
                2 to "Slim stick waved before a clever _____",
                3 to "Worn-down relic from an ancient _____",
                4 to "Black-and-white swimmer often called a killer _____",
                5 to "Brief awkward pause before the next _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "STACK",
                "4A" to "SHEET",
                "5A" to "HOTEL",
                "6A" to "PUNCH",
                "7A" to "QUEST",
                "1D" to "RIDGE",
                "2D" to "TRICK",
                "3D" to "WORLD",
                "4D" to "WHALE",
                "5D" to "SCENE"
            )
        ),
        // #6 (Sat Lv 6 · Tough, off=5) — A={1:BIT, 4:WADE, 5:TOKEN, 6:AREA, 7:PER} | D={1:BAKER, 2:IDEA, 3:TEN, 4:WORE, 5:TAP}
        PuzzleDefinition(
            id = 6,
            title = "Market Token",
            editionTag = "Sat #6",
            difficulty = "Tough",
            difficultyLevel = 6,
            dayOfWeekName = "Saturday",
            dayOffsetFromLaunch = 5,
            gridRows = listOf(
                "##BIT",
                "#WADE",
                "TOKEN",
                "AREA#",
                "PER##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "BREAD",
            acrossClues = mapOf(
                1 to "Tiny shaving chipped off a brass _____",
                4 to "Walk slowly across a shallow _____",
                5 to "Round metal coin traded at a fair _____",
                6 to "Measured floor footprint inside a wide _____",
                7 to "Rate word placed between price and each _____"
            ),
            downClues = mapOf(
                1 to "Craftsperson shaping fresh loaves of warm _____",
                2 to "Sudden spark sketched quickly on scrap _____",
                3 to "Exact count across a pair of open _____",
                4 to "Kept a heavy coat on against the _____",
                5 to "Light knuckle rap on heavy wooden _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "PIECE",
                "4A" to "CREEK",
                "5A" to "BOOTH",
                "6A" to "SPACE",
                "7A" to "POUND",
                "1D" to "BREAD",
                "2D" to "PAPER",
                "3D" to "HANDS",
                "4D" to "CHILL",
                "5D" to "DOORS"
            )
        ),
        // #7 (Sun Lv 7 · Hardest, off=6) — A={1:CAP, 4:ROBE, 5:VAULT, 6:ACRE, 7:NET} | D={1:COURT, 2:ABLE, 3:PET, 4:RACE, 5:VAN}
        PuzzleDefinition(
            id = 7,
            title = "Sunday Vault",
            editionTag = "Sun #7",
            difficulty = "Hardest",
            difficultyLevel = 7,
            dayOfWeekName = "Sunday",
            dayOffsetFromLaunch = 6,
            gridRows = listOf(
                "##CAP",
                "#ROBE",
                "VAULT",
                "ACRE#",
                "NET##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "BENCH",
            acrossClues = mapOf(
                1 to "Self-imposed ceiling limiting how much you _____",
                4 to "Plush lounge wrap hanging beside a bath _____",
                5 to "Reinforced chamber guarding a priceless _____",
                6 to "Surveyed parcel spanning a quiet _____",
                7 to "Bottom-line profit kept after paying all _____"
            ),
            downClues = mapOf(
                1 to "Marble chamber watched from the judge's _____",
                2 to "Skilled enough to handle a demanding _____",
                3 to "Affectionate companion curling by a warm _____",
                4 to "High-stakes sprint rounding the final _____",
                5 to "Roomy hauler packed full for long road _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "SPEND",
                "4A" to "TOWEL",
                "5A" to "RELIC",
                "6A" to "FIELD",
                "7A" to "COSTS",
                "1D" to "BENCH",
                "2D" to "SHIFT",
                "3D" to "STOVE",
                "4D" to "CURVE",
                "5D" to "TOURS"
            )
        ),
        // #8 (Mon Lv 1 · Easiest, off=7) — A={1:EVE, 4:FLEA, 5:HABIT, 6:IRON, 7:DEW} | D={1:ELBOW, 2:VEIN, 3:EAT, 4:FARE, 5:HID}
        PuzzleDefinition(
            id = 8,
            title = "Easy Warmup",
            editionTag = "Mon #8",
            difficulty = "Easiest",
            difficultyLevel = 1,
            dayOfWeekName = "Monday",
            dayOffsetFromLaunch = 7,
            gridRows = listOf(
                "##EVE",
                "#FLEA",
                "HABIT",
                "IRON#",
                "DEW##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "WRIST",
            acrossClues = mapOf(
                1 to "Quiet night right before a festive _____",
                4 to "Tiny jumper hiding on a furry _____",
                5 to "Helpful routine you keep up every _____",
                6 to "Hot metal tool that flattens a wrinkled _____",
                7 to "Cool clear drops resting on morning _____"
            ),
            downClues = mapOf(
                1 to "Joint in the middle between shoulder and _____",
                2 to "Tiny vessel carrying water through a green _____",
                3 to "Enjoy a tasty bite during midday _____",
                4 to "Ticket price paid before boarding a city _____",
                5 to "Tucked out of sight inside an old _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "PARTY",
                "4A" to "PUPPY",
                "5A" to "NIGHT",
                "6A" to "SHIRT",
                "7A" to "GRASS",
                "1D" to "WRIST",
                "2D" to "PLANT",
                "3D" to "LUNCH",
                "4D" to "TRAIN",
                "5D" to "CHEST"
            )
        ),
        // #9 (Tue Lv 2 · Easy, off=8) — A={1:HOG, 4:LOVE, 5:PANEL, 6:EVER, 7:PAY} | D={1:HONEY, 2:OVER, 3:GEL, 4:LAVA, 5:PEP}
        PuzzleDefinition(
            id = 9,
            title = "Sweet Drizzle",
            editionTag = "Tue #9",
            difficulty = "Easy",
            difficultyLevel = 2,
            dayOfWeekName = "Tuesday",
            dayOffsetFromLaunch = 8,
            gridRows = listOf(
                "##HOG",
                "#LOVE",
                "PANEL",
                "EVER#",
                "PAY##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "COMBS",
            acrossClues = mapOf(
                1 to "Chubby farm pig rolling through a damp _____",
                4 to "Warm affection felt deep inside your _____",
                5 to "Flat wooden section nailed onto a backyard _____",
                6 to "Word meaning once or across all _____",
                7 to "Hand over money at the corner _____"
            ),
            downClues = mapOf(
                1 to "Golden sweet nectar stored in wax _____",
                2 to "Positioned directly above a fluffy white _____",
                3 to "Clear styling paste combed into neat _____",
                4 to "Glowing molten rock sliding down a steep _____",
                5 to "Burst of energy following a quick _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "MARSH",
                "4A" to "HEART",
                "5A" to "FENCE",
                "6A" to "TIMES",
                "7A" to "STORE",
                "1D" to "COMBS",
                "2D" to "CLOUD",
                "3D" to "LOCKS",
                "4D" to "SLOPE",
                "5D" to "SNACK"
            )
        ),
        // #10 (Wed Lv 3 · Gentle, off=9) — A={1:FIT, 4:PATH, 5:OUNCE, 6:ARCH, 7:KEY} | D={1:FANCY, 2:ITCH, 3:THE, 4:PURE, 5:OAK}
        PuzzleDefinition(
            id = 10,
            title = "Crisp Measure",
            editionTag = "Wed #10",
            difficulty = "Gentle",
            difficultyLevel = 3,
            dayOfWeekName = "Wednesday",
            dayOffsetFromLaunch = 9,
            gridRows = listOf(
                "##FIT",
                "#PATH",
                "OUNCE",
                "ARCH#",
                "KEY##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "EVENT",
            acrossClues = mapOf(
                1 to "In great shape after a lap on the _____",
                4 to "Narrow dirt trail winding through quiet _____",
                5 to "Small weight measured on a kitchen _____",
                6 to "Curved stone doorway above a grand _____",
                7 to "Shiny metal opener built for heavy _____"
            ),
            downClues = mapOf(
                1 to "Dressed up elegantly for a formal _____",
                2 to "Light skin tickle eased by a soft _____",
                3 to "Common article placed right before specific _____",
                4 to "Clean and unmixed, like clear spring _____",
                5 to "Sturdy shade tree that drops a brown _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "TRACK",
                "4A" to "WOODS",
                "5A" to "SCALE",
                "6A" to "ENTRY",
                "7A" to "LOCKS",
                "1D" to "EVENT",
                "2D" to "BRUSH",
                "3D" to "NOUNS",
                "4D" to "WATER",
                "5D" to "ACORN"
            )
        ),
        // #11 (Thu Lv 4 · Moderate, off=10) — A={1:TEA, 4:SOAR, 5:ROAST, 6:ELSE, 7:DOT} | D={1:TOAST, 2:EASE, 3:ART, 4:SOLO, 5:RED}
        PuzzleDefinition(
            id = 11,
            title = "Griddle Special",
            editionTag = "Thu #11",
            difficulty = "Moderate",
            difficultyLevel = 4,
            dayOfWeekName = "Thursday",
            dayOffsetFromLaunch = 10,
            gridRows = listOf(
                "##TEA",
                "#SOAR",
                "ROAST",
                "ELSE#",
                "DOT##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "JELLY",
            acrossClues = mapOf(
                1 to "Hot steeped leaf _____ poured into a mug",
                4 to "Rise high overhead like a graceful _____",
                5 to "Slow-cook a savory meal on a hot _____",
                6 to "Something _____ waiting on the menu",
                7 to "Tiny round mark shaped like a _____"
            ),
            downClues = mapOf(
                1 to "Warm crispy bread topped with sweet _____",
                2 to "Calm comfort free of any _____",
                3 to "Painted work displayed inside a bright _____",
                4 to "Performed alone upon a quiet _____",
                5 to "Bright ruby hue of a ripe _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "DRINK",
                "4A" to "CRANE",
                "5A" to "STOVE",
                "6A" to "EXTRA",
                "7A" to "SPECK",
                "1D" to "JELLY",
                "2D" to "WORRY",
                "3D" to "FRAME",
                "4D" to "STAGE",
                "5D" to "APPLE"
            )
        ),
        // #12 (Fri Lv 5 · Tricky, off=11) — A={1:MOB, 4:ZONE, 5:SINCE, 6:KNEE, 7:ICY} | D={1:MONEY, 2:ONCE, 3:BEE, 4:ZINC, 5:SKI}
        PuzzleDefinition(
            id = 12,
            title = "Midnight Shift",
            editionTag = "Fri #12",
            difficulty = "Tricky",
            difficultyLevel = 5,
            dayOfWeekName = "Friday",
            dayOffsetFromLaunch = 11,
            gridRows = listOf(
                "##MOB",
                "#ZONE",
                "SINCE",
                "KNEE#",
                "ICY##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "CLERK",
            acrossClues = mapOf(
                1 to "Restless crowd surging across a bright _____",
                4 to "Color-coded district mapped inside a _____",
                5 to "Word counting forward from an earlier _____",
                6 to "Hinged leg bend centered on a flexing _____",
                7 to "Slick with frost, like a frozen winter _____"
            ),
            downClues = mapOf(
                1 to "Crisp bills counted quickly by a bank _____",
                2 to "On a single occasion, never _____",
                3 to "Striped pollinator visiting a fragrant _____",
                4 to "Pale silver metal keeping iron from turning _____",
                5 to "Carve brisk turns down a snowy _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "PLAZA",
                "4A" to "METRO",
                "5A" to "MONTH",
                "6A" to "JOINT",
                "7A" to "PORCH",
                "1D" to "CLERK",
                "2D" to "TWICE",
                "3D" to "BLOOM",
                "4D" to "RUSTY",
                "5D" to "SLOPE"
            )
        ),
        // #13 (Sat Lv 6 · Tough, off=12) — A={1:OWL, 4:CARE, 5:BAKED, 6:EVEN, 7:DEN} | D={1:OAKEN, 2:WREN, 3:LED, 4:CAVE, 5:BED}
        PuzzleDefinition(
            id = 13,
            title = "Oaken Hearth",
            editionTag = "Sat #13",
            difficulty = "Tough",
            difficultyLevel = 6,
            dayOfWeekName = "Saturday",
            dayOffsetFromLaunch = 12,
            gridRows = listOf(
                "##OWL",
                "#CARE",
                "BAKED",
                "EVEN#",
                "DEN##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "WOODS",
            acrossClues = mapOf(
                1 to "Silent night hunter watching from a high _____",
                4 to "Gentle tending given to a fragile _____",
                5 to "Browned golden on a hot oven _____",
                6 to "Tied score meaning neither rival stands _____",
                7 to "Cozy side parlor centered around a plush _____"
            ),
            downClues = mapOf(
                1 to "Built of sturdy timber cut from deep _____",
                2 to "Lively songbird darting through dense _____",
                3 to "Guided travelers safely down a foggy _____",
                4 to "Echoing stone grotto hiding a quiet _____",
                5 to "Soft frame draped with quilts for deep _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "PERCH",
                "4A" to "PLANT",
                "5A" to "SHEET",
                "6A" to "AHEAD",
                "7A" to "COUCH",
                "1D" to "WOODS",
                "2D" to "BRUSH",
                "3D" to "TRAIL",
                "4D" to "BROOK",
                "5D" to "SLEEP"
            )
        ),
        // #14 (Sun Lv 7 · Hardest, off=13) — A={1:PRY, 4:FREE, 5:FLINT, 6:OUST, 7:GEM} | D={1:PRISM, 2:RENT, 3:YET, 4:FLUE, 5:FOG}
        PuzzleDefinition(
            id = 14,
            title = "Sunday Flint",
            editionTag = "Sun #14",
            difficulty = "Hardest",
            difficultyLevel = 7,
            dayOfWeekName = "Sunday",
            dayOffsetFromLaunch = 13,
            gridRows = listOf(
                "##PRY",
                "#FREE",
                "FLINT",
                "OUST#",
                "GEM##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = "LIGHT",
            acrossClues = mapOf(
                1 to "Wedge loose a stubborn lid using a _____",
                4 to "Unburdened promise offering a clean _____",
                5 to "Hard spark-stone carried in a camp _____",
                6 to "Swiftly unseat a rival from their _____",
                7 to "Faceted jewel gleaming inside a royal _____"
            ),
            downClues = mapOf(
                1 to "Cut glass triangle refracting bright _____",
                2 to "Monthly fee paid toward a corner _____",
                3 to "Short word signaling hope despite early _____",
                4 to "Brick chimney shaft venting a hot _____",
                5 to "Thick harbor mist dimming a brass _____"
            ),
            clueWordleWords = mapOf(
                "1A" to "LEVER",
                "4A" to "SLATE",
                "5A" to "POUCH",
                "6A" to "CHAIR",
                "7A" to "CROWN",
                "1D" to "LIGHT",
                "2D" to "SUITE",
                "3D" to "DOUBT",
                "4D" to "STOVE",
                "5D" to "TORCH"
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

    /** Applies the Sunday 11:59 PM rollover lead so Sun 23:59 becomes the upcoming Monday. */
    private fun effectiveCalendar(now: Calendar = Calendar.getInstance()): Calendar =
        (now.clone() as Calendar).apply {
            timeInMillis += ROLLOVER_LEAD_MS
        }

    /**
     * Exact whole-day offset from launch epoch (Mon, Dec 14, 2026) in local timezone,
     * advancing at 11:59 PM each night for Sunday 11:59 PM weekly rollover.
     */
    fun daysSinceLaunch(now: Calendar = Calendar.getInstance()): Int {
        val start = launchCalendar()
        val effective = midnightCalendar(effectiveCalendar(now))
        val diffMs = effective.timeInMillis - start.timeInMillis
        // Round to absorb DST 23/25-hour transitions cleanly
        return Math.round(diffMs.toDouble() / DAY_MS.toDouble()).toInt()
    }

    /** 0-based active week index (advances every Sunday at 11:59:00 PM local time, infinitely). */
    fun currentWeekIndex(todayOffset: Int = daysSinceLaunch()): Int =
        if (todayOffset >= 0) todayOffset / 7 else 0

    /** 0-based week index (Mon–Sun) for any puzzle. */
    fun weekIndexForPuzzle(puzzle: PuzzleDefinition): Int =
        (puzzle.dayOffsetFromLaunch / 7).coerceAtLeast(0)

    /** Returns the 7 puzzles (Mon Lv1 .. Sun Lv7) for a specific week index (infinite). */
    fun getWeekPuzzles(weekIndex: Int): List<PuzzleDefinition> {
        val safeWeek = weekIndex.coerceAtLeast(0)
        if (safeWeek < 2) {
            val startIdx = safeWeek * 7
            return puzzles.subList(startIdx, (startIdx + 7).coerceAtMost(puzzles.size))
        }
        val generated = WeeklyPuzzleGenerator.generateWeek(safeWeek)
        if (generated.isNotEmpty()) return generated
        // Fallback before raw bank loads (e.g. headless initialization)
        val templateWeek = puzzles.subList(0, 7)
        return templateWeek.mapIndexed { dayInWeek, base ->
            val offset = safeWeek * 7 + dayInWeek
            val id = offset + 1
            base.copy(
                id = id,
                editionTag = "${base.dayOfWeekName.take(3)} #$id",
                dayOffsetFromLaunch = offset
            )
        }
    }

    /** Strictly returns ONLY the single currently published week (7 puzzles). */
    fun currentWeekPuzzles(todayOffset: Int = daysSinceLaunch()): List<PuzzleDefinition> =
        getWeekPuzzles(currentWeekIndex(todayOffset))

    /** True if the puzzle belongs to the single active published week. */
    fun isInCurrentWeek(puzzle: PuzzleDefinition, todayOffset: Int = daysSinceLaunch()): Boolean =
        weekIndexForPuzzle(puzzle) == currentWeekIndex(todayOffset)

    /** Returns true if the puzzle belongs to the active week AND has reached its release day. */
    fun isPublished(puzzle: PuzzleDefinition, todayOffset: Int = daysSinceLaunch()): Boolean {
        return isInCurrentWeek(puzzle, todayOffset) && puzzle.dayOffsetFromLaunch <= todayOffset
    }

    /** Returns all unlocked puzzles within the single active week. */
    fun publishedPuzzles(todayOffset: Int = daysSinceLaunch()): List<PuzzleDefinition> {
        val week = currentWeekPuzzles(todayOffset)
        val unlocked = week.filter { it.dayOffsetFromLaunch <= todayOffset }
        return if (unlocked.isEmpty()) listOf(getTodayPuzzle(todayOffset)) else unlocked
    }

    /** Returns today's scheduled daily puzzle from the active week (Monday=Lv1 .. Sunday=Lv7). */
    fun getTodayPuzzle(todayOffset: Int = daysSinceLaunch()): PuzzleDefinition {
        val safeOff = todayOffset.coerceAtLeast(0)
        val week = getWeekPuzzles(safeOff / 7)
        return week[(safeOff % 7).coerceIn(0, week.lastIndex)]
    }

    /** Exact epoch timestamp (ms) of the next Sunday 11:59:00 PM local weekly generation. */
    fun nextWeeklyDropTimeMs(now: Calendar = Calendar.getInstance()): Long {
        val nextWeek = currentWeekIndex(daysSinceLaunch(now)) + 1
        return launchCalendar().apply {
            add(Calendar.DAY_OF_MONTH, nextWeek * 7)
            timeInMillis -= ROLLOVER_LEAD_MS
        }.timeInMillis
    }

    /** Milliseconds remaining until the next Sunday 11:59 PM weekly puzzle drop. */
    fun msUntilNextWeeklyDrop(now: Calendar = Calendar.getInstance()): Long =
        (nextWeeklyDropTimeMs(now) - now.timeInMillis).coerceAtLeast(0L)

    /** Human-readable countdown, e.g. "5d 18h 16m" or "12m 30s". */
    fun formatNextWeeklyDropCountdown(now: Calendar = Calendar.getInstance()): String {
        val totalSec = msUntilNextWeeklyDrop(now) / 1000L
        val days = totalSec / 86400L
        val hours = (totalSec % 86400L) / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return when {
            days > 0 -> "${days}d ${hours}h ${mins}m"
            hours > 0 -> "${hours}h ${mins}m"
            mins > 0 -> "${mins}m ${secs}s"
            else -> "${secs}s"
        }
    }

    /** Formats a puzzle's publish date, e.g. "Tue, Dec 29". */
    fun formatPublishDate(puzzle: PuzzleDefinition): String {
        val cal = launchCalendar().apply {
            add(Calendar.DAY_OF_MONTH, puzzle.dayOffsetFromLaunch)
        }
        return SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.time)
    }

    /** Formats the exact upcoming Sunday drop date, e.g. "Sun, Jan 3 at 11:59 PM". */
    fun formatNextWeeklyDropLabel(now: Calendar = Calendar.getInstance()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nextWeeklyDropTimeMs(now) }
        return "${SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.time)} at 11:59 PM"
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

    /** Formats a week's Mon–Sun date span, e.g. "Dec 28 – Jan 3". */
    fun formatWeekRange(weekIndex: Int): String {
        val fmt = SimpleDateFormat("MMM d", Locale.getDefault())
        val start = launchCalendar().apply { add(Calendar.DAY_OF_MONTH, weekIndex * 7) }
        val end = launchCalendar().apply { add(Calendar.DAY_OF_MONTH, weekIndex * 7 + 6) }
        return "${fmt.format(start.time)} – ${fmt.format(end.time)}"
    }

    val defaultPuzzleId: Int
        get() = getTodayPuzzle().id

    /** Resolves ANY historical, current, or future puzzle ID deterministically (infinite). */
    fun getPuzzleById(id: Int): PuzzleDefinition {
        if (id < 1) return getTodayPuzzle()
        val weekIdx = (id - 1) / 7
        val dayInWeek = (id - 1) % 7
        val week = getWeekPuzzles(weekIdx)
        return week.getOrElse(dayInWeek) { getTodayPuzzle() }
    }
}
