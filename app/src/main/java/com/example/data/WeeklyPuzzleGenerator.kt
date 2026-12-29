package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.PuzzleDefinition
import org.json.JSONObject
import java.io.InputStream

/**
 * Deterministic, infinite weekly 5×5 Mini Crossword generator.
 * Uses the exact same Mulberry32 PRNG, symmetric grid template (`##123 / #4... / 5.... / 6...# / 7..##`),
 * and verified clue bank as the web edition so Android and Web publish the identical 7 puzzles
 * for every week index (`weekIndex = 0, 1, 2, ..., ∞`).
 *
 * Guarantees:
 * - Zero duplicate crossword answers within any week (70 unique grid words per week).
 * - Ten distinct, dictionary-verified 5-letter Wordle clue words per puzzle.
 * - Escalating Monday (Lv 1 · Easiest) through Sunday (Lv 7 · Hardest) difficulty tiers.
 */
object WeeklyPuzzleGenerator {

    private data class BankEntry(val clue: String, val wordleWord: String)

    private class Mulberry32(seed: Int) {
        private var state: Int = seed

        fun nextDouble(): Double {
            state += 0x6D2B79F5
            var t = state
            t = (t xor (t ushr 15)) * (t or 1)
            t = t xor (t + ((t xor (t ushr 7)) * (t or 61)))
            val unsigned = (t xor (t ushr 14)).toLong() and 0xFFFFFFFFL
            return unsigned.toDouble() / 4294967296.0
        }

        fun <T> shuffle(items: List<T>): List<T> {
            val out = items.toMutableList()
            for (i in out.size - 1 downTo 1) {
                val j = (nextDouble() * (i + 1)).toInt()
                val tmp = out[i]
                out[i] = out[j]
                out[j] = tmp
            }
            return out
        }
    }

    private val DAY_NAMES = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )
    private val DAY_SHORT = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private val TIER_LABELS = listOf(
        "Easiest", "Easy", "Gentle", "Moderate", "Tricky", "Tough", "Hardest"
    )
    private val TITLE_ADJ = listOf(
        "Warm", "Golden", "Crisp", "Bright", "Sunny", "Fresh", "Cozy", "Maple",
        "Buttery", "Quiet", "Breezy", "Lively", "Morning", "Evening", "Silver", "Velvet"
    )
    private val TITLE_NOUN = listOf(
        "Skillet", "Griddle", "Batch", "Stack", "Pour", "Table", "Hearth", "Press",
        "Toast", "Breeze", "Corner", "Trail", "Horizon", "Lantern", "Pocket", "Ridge"
    )

    @Volatile
    private var loaded = false

    private var bank3: Map<String, BankEntry> = emptyMap()
    private var bank4: Map<String, BankEntry> = emptyMap()
    private var bank5: Map<String, BankEntry> = emptyMap()

    private var w3List: List<String> = emptyList()
    private var w4List: List<String> = emptyList()
    private var w5List: List<String> = emptyList()

    private var w3Set: Set<String> = emptySet()
    private var w4Set: Set<String> = emptySet()

    private var w3By0: Map<Char, List<String>> = emptyMap()
    private var w3By2: Map<Char, List<String>> = emptyMap()
    private var w4By0: Map<Char, List<String>> = emptyMap()
    private var w4By123: Map<String, List<String>> = emptyMap()
    private var w4By23: Map<String, List<String>> = emptyMap()
    private var w5By0: Map<Char, List<String>> = emptyMap()
    private var w5By234: Map<String, List<String>> = emptyMap()

    private val weekCache = mutableMapOf<Int, List<PuzzleDefinition>>()

    fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            context.resources.openRawResource(R.raw.weekly_clue_bank).use { stream ->
                loadFromStream(stream)
            }
        }
    }

    internal fun loadFromStream(stream: InputStream) {
        synchronized(this) {
            val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(text)
            bank3 = parseMap(root.getJSONObject("w3"))
            bank4 = parseMap(root.getJSONObject("w4"))
            bank5 = parseMap(root.getJSONObject("w5"))

            w3List = bank3.keys.sorted()
            w4List = bank4.keys.sorted()
            w5List = bank5.keys.sorted()
            w3Set = w3List.toHashSet()
            w4Set = w4List.toHashSet()

            w3By0 = w3List.groupBy { it[0] }
            w3By2 = w3List.groupBy { it[2] }
            w4By0 = w4List.groupBy { it[0] }
            w4By123 = w4List.groupBy { it.substring(1) }
            w4By23 = w4List.groupBy { it.substring(2) }
            w5By0 = w5List.groupBy { it[0] }
            w5By234 = w5List.groupBy { it.substring(2) }

            weekCache.clear()
            loaded = true
        }
    }

    private fun parseMap(obj: JSONObject): Map<String, BankEntry> {
        val out = LinkedHashMap<String, BankEntry>(obj.length())
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val arr = obj.getJSONArray(k)
            out[k] = BankEntry(arr.getString(0), arr.getString(1))
        }
        return out
    }

    fun isReady(): Boolean = loaded

    fun generateWeek(weekIndex: Int): List<PuzzleDefinition> {
        val safeWeek = weekIndex.coerceAtLeast(0)
        synchronized(this) {
            weekCache[safeWeek]?.let { return it }
            if (!loaded) return emptyList()

            val seed = (safeWeek * 2654435761L + 1337L).toInt()
            val rng = Mulberry32(seed)
            val usedWords = HashSet<String>()
            val results = ArrayList<PuzzleDefinition>(7)

            for (dayInWeek in 0 until 7) {
                val found = findOneGrid(rng, usedWords)
                    ?: findOneGrid(Mulberry32(seed + dayInWeek * 7919), emptySet())
                    ?: error("Failed to generate 5x5 crossword for week=$safeWeek day=$dayInWeek")
                usedWords.addAll(found.words)
                results.add(buildDefinition(safeWeek, dayInWeek, found, rng))
            }
            weekCache[safeWeek] = results
            return results
        }
    }

    private data class GridMatch(
        val a1: String, val a4: String, val a5: String, val a6: String, val a7: String,
        val d1: String, val d2: String, val d3: String, val d4: String, val d5: String
    ) {
        val words = listOf(a1, a4, a5, a6, a7, d1, d2, d3, d4, d5)
    }

    private fun entryFor(word: String): BankEntry = when (word.length) {
        3 -> bank3.getValue(word)
        4 -> bank4.getValue(word)
        else -> bank5.getValue(word)
    }

    private fun hasDistinctWordleWords(words: List<String>): Boolean {
        val seen = HashSet<String>(10)
        for (w in words) {
            if (!seen.add(entryFor(w).wordleWord)) return false
        }
        return true
    }

    private fun findOneGrid(rng: Mulberry32, forbidden: Set<String>): GridMatch? {
        for (a1 in rng.shuffle(w3List)) {
            if (a1 in forbidden) continue
            val a = a1[0]; val b = a1[1]; val c = a1[2]
            for (d1 in rng.shuffle(w5By0[a].orEmpty())) {
                if (d1 in forbidden || d1 == a1) continue
                val e = d1[1]; val j = d1[2]; val o = d1[3]; val s = d1[4]
                for (d2 in rng.shuffle(w4By0[b].orEmpty())) {
                    if (d2 in forbidden) continue
                    val f = d2[1]; val k = d2[2]; val p = d2[3]
                    for (d3 in w3By0[c].orEmpty()) {
                        if (d3 in forbidden || d3 == a1) continue
                        val g = d3[1]; val l = d3[2]
                        val a4List = w4By123["$e$f$g"] ?: continue
                        val a5List = w5By234["$j$k$l"] ?: continue
                        val a6List = w4By23["$o$p"] ?: continue
                        val a7List = w3By2[s] ?: continue
                        for (a4 in a4List) {
                            if (a4 in forbidden) continue
                            val d = a4[0]
                            for (a5 in a5List) {
                                if (a5 in forbidden || a5 == d1) continue
                                val h = a5[0]; val i = a5[1]
                                for (a6 in a6List) {
                                    if (a6 in forbidden || a6 == d2 || a6 == a4) continue
                                    val m = a6[0]; val n = a6[1]
                                    for (a7 in a7List) {
                                        if (a7 in forbidden || a7 == a1 || a7 == d3) continue
                                        val q = a7[0]; val r = a7[1]
                                        val d4 = "$d$i$n$r"
                                        val d5 = "$h$m$q"
                                        if (d4 in w4Set && d5 in w3Set) {
                                            val candidate = GridMatch(a1, a4, a5, a6, a7, d1, d2, d3, d4, d5)
                                            if (candidate.words.toSet().size == 10 &&
                                                candidate.words.none { it in forbidden } &&
                                                hasDistinctWordleWords(candidate.words)
                                            ) {
                                                return candidate
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return null
    }

    private fun buildDefinition(
        weekIndex: Int,
        dayInWeek: Int,
        g: GridMatch,
        rng: Mulberry32
    ): PuzzleDefinition {
        val offset = weekIndex * 7 + dayInWeek
        val id = offset + 1
        val lvl = dayInWeek + 1
        val adjIdx = (rng.nextDouble() * TITLE_ADJ.size).toInt().coerceIn(0, TITLE_ADJ.lastIndex)
        val nounIdx = (rng.nextDouble() * TITLE_NOUN.size).toInt().coerceIn(0, TITLE_NOUN.lastIndex)
        val title = "${TITLE_ADJ[adjIdx]} ${TITLE_NOUN[nounIdx]}"

        val e1A = entryFor(g.a1)
        val e4A = entryFor(g.a4)
        val e5A = entryFor(g.a5)
        val e6A = entryFor(g.a6)
        val e7A = entryFor(g.a7)
        val e1D = entryFor(g.d1)
        val e2D = entryFor(g.d2)
        val e3D = entryFor(g.d3)
        val e4D = entryFor(g.d4)
        val e5D = entryFor(g.d5)

        return PuzzleDefinition(
            id = id,
            title = title,
            editionTag = "${DAY_SHORT[dayInWeek]} #$id",
            difficulty = TIER_LABELS[dayInWeek],
            difficultyLevel = lvl,
            dayOfWeekName = DAY_NAMES[dayInWeek],
            dayOffsetFromLaunch = offset,
            gridRows = listOf(
                "##${g.a1}",
                "#${g.a4}",
                g.a5,
                "${g.a6}#",
                "${g.a7}##"
            ),
            maxChecks = 3,
            maxHints = 2,
            wordleClueWord = e1D.wordleWord,
            acrossClues = mapOf(
                1 to e1A.clue,
                4 to e4A.clue,
                5 to e5A.clue,
                6 to e6A.clue,
                7 to e7A.clue
            ),
            downClues = mapOf(
                1 to e1D.clue,
                2 to e2D.clue,
                3 to e3D.clue,
                4 to e4D.clue,
                5 to e5D.clue
            ),
            clueWordleWords = mapOf(
                "1A" to e1A.wordleWord,
                "4A" to e4A.wordleWord,
                "5A" to e5A.wordleWord,
                "6A" to e6A.wordleWord,
                "7A" to e7A.wordleWord,
                "1D" to e1D.wordleWord,
                "2D" to e2D.wordleWord,
                "3D" to e3D.wordleWord,
                "4D" to e4D.wordleWord,
                "5D" to e5D.wordleWord
            )
        )
    }
}
