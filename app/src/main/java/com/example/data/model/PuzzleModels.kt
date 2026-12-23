package com.example.data.model

import androidx.compose.runtime.Immutable

enum class Direction(val shortLabel: String) {
    ACROSS("A"),
    DOWN("D")
}

enum class LetterFeedback {
    NONE,
    ABSENT,
    PRESENT,
    CORRECT
}

enum class PuzzleStatus {
    IN_PROGRESS,
    WON,
    LOST,
    GAVE_UP
}

enum class WordleStatus {
    PLAYING,
    WON,
    LOST
}

@Immutable
data class WordleState(
    val guesses: List<WordGuess> = emptyList(),
    val currentGuess: String = "",
    val status: WordleStatus = WordleStatus.PLAYING,
    val unlockedCrossword: Boolean = false,
    val flipRowIndex: Int = -1,
    val flipTriggerId: Int = 0,
    val shakeCounter: Int = 0
) {
    val maxAttempts: Int = 6
    val wordLength: Int = 5
}

@Immutable
data class CellKey(val row: Int, val col: Int)

@Immutable
data class WordGuess(
    val guess: String,
    val feedback: List<LetterFeedback>
)

@Immutable
data class PuzzleClue(
    val number: Int,
    val direction: Direction,
    val row: Int,
    val col: Int,
    val length: Int,
    val answer: String,
    val clueText: String
) {
    val wordKey: String get() = "${number}${direction.shortLabel}"

    val cells: List<CellKey>
        get() = List(length) { index ->
            if (direction == Direction.ACROSS) CellKey(row, col + index)
            else CellKey(row + index, col)
        }

    fun contains(cell: CellKey): Boolean = cells.contains(cell)
}

@Immutable
data class PuzzleDefinition(
    val id: Int,
    val title: String,
    val editionTag: String,
    val difficulty: String,
    val difficultyLevel: Int, // 1 = Monday (Easiest) .. 7 = Sunday (Hardest)
    val dayOfWeekName: String,
    val dayOffsetFromLaunch: Int, // Days since Mon, Dec 14, 2026
    val gridRows: List<String>,
    val maxChecks: Int,
    val maxHints: Int,
    val acrossClues: Map<Int, String>,
    val downClues: Map<Int, String>,
    val wordleClueWord: String = "",
    val clueWordleWords: Map<String, String> = emptyMap()
) {
    val size: Int = 5

    val cellNumbers: Map<CellKey, Int>
    val clues: List<PuzzleClue>
    val whiteCells: Set<CellKey>

    init {
        val numbers = mutableMapOf<CellKey, Int>()
        val derivedClues = mutableListOf<PuzzleClue>()
        val whites = mutableSetOf<CellKey>()
        var nextNum = 1

        for (r in 0 until size) {
            for (c in 0 until size) {
                if (gridRows[r][c] == '#') continue
                val key = CellKey(r, c)
                whites.add(key)

                val startsAcross = (c == 0 || gridRows[r][c - 1] == '#') &&
                    (c + 1 < size && gridRows[r][c + 1] != '#')
                val startsDown = (r == 0 || gridRows[r - 1][c] == '#') &&
                    (r + 1 < size && gridRows[r + 1][c] != '#')

                if (startsAcross || startsDown) {
                    val num = nextNum++
                    numbers[key] = num

                    if (startsAcross) {
                        val sb = StringBuilder()
                        var cc = c
                        while (cc < size && gridRows[r][cc] != '#') {
                            sb.append(gridRows[r][cc])
                            cc++
                        }
                        val answer = sb.toString()
                        derivedClues.add(
                            PuzzleClue(
                                number = num,
                                direction = Direction.ACROSS,
                                row = r,
                                col = c,
                                length = answer.length,
                                answer = answer,
                                clueText = acrossClues[num] ?: "Clue for $answer"
                            )
                        )
                    }

                    if (startsDown) {
                        val sb = StringBuilder()
                        var rr = r
                        while (rr < size && gridRows[rr][c] != '#') {
                            sb.append(gridRows[rr][c])
                            rr++
                        }
                        val answer = sb.toString()
                        derivedClues.add(
                            PuzzleClue(
                                number = num,
                                direction = Direction.DOWN,
                                row = r,
                                col = c,
                                length = answer.length,
                                answer = answer,
                                clueText = downClues[num] ?: "Clue for $answer"
                            )
                        )
                    }
                }
            }
        }

        cellNumbers = numbers
        clues = derivedClues.sortedWith(
            compareBy<PuzzleClue> { if (it.direction == Direction.ACROSS) 0 else 1 }
                .thenBy { it.number }
        )
        whiteCells = whites
    }

    fun isBlack(row: Int, col: Int): Boolean = gridRows[row][col] == '#'

    fun answerCharAt(row: Int, col: Int): Char = gridRows[row][col]

    fun getClue(wordKey: String): PuzzleClue? = clues.firstOrNull { it.wordKey == wordKey }

    fun getClueForCell(cell: CellKey, preferredDirection: Direction): PuzzleClue? {
        return clues.firstOrNull { it.direction == preferredDirection && it.contains(cell) }
            ?: clues.firstOrNull { it.contains(cell) }
    }

    fun acrossClueList(): List<PuzzleClue> = clues.filter { it.direction == Direction.ACROSS }

    fun downClueList(): List<PuzzleClue> = clues.filter { it.direction == Direction.DOWN }

    /**
     * Center 5-letter Across entry whose clue is unlocked by solving the Standard Wordle stage.
     */
    val wordleAnchorClue: PuzzleClue
        get() = clues.firstOrNull { it.direction == Direction.ACROSS && it.row == 2 && it.length == 5 }
            ?: clues.first { it.length == 5 }

    /**
     * The 5-letter secret Wordle word that unlocks the missing keyword (`_____`) inside [wordKey]'s clue.
     */
    fun wordleWordForClue(wordKey: String): String? =
        clueWordleWords[wordKey]?.uppercase()

    /**
     * Renders [clue]'s text with its missing keyword filled in when [unlocked] is true,
     * or left as `_____` while its Wordle is still unsolved.
     */
    fun displayClueText(clue: PuzzleClue, unlocked: Boolean): String {
        val w = wordleWordForClue(clue.wordKey) ?: return clue.clueText
        return if (unlocked) clue.clueText.replace("_____", w) else clue.clueText
    }

    /**
     * Legacy helper retained for compatibility.
     */
    val wordleTargetWord: String
        get() = wordleWordForClue(wordleAnchorClue.wordKey)
            ?: wordleClueWord.ifBlank { wordleAnchorClue.answer }.uppercase()
}

@Immutable
data class GameStats(
    val played: Int = 0,
    val won: Int = 0,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    val fastestSeconds: Int? = null,
    val checkDistribution: Map<String, Int> = linkedMapOf(
        "0" to 0,
        "1" to 0,
        "2" to 0,
        "3+" to 0
    )
) {
    val winPercent: Int
        get() = if (played == 0) 0 else ((won * 100f) / played).toInt()
}
