package com.example.game

import com.example.data.model.CellKey
import com.example.data.model.LetterFeedback
import com.example.data.model.PuzzleClue
import com.example.data.model.PuzzleDefinition
import com.example.data.model.WordGuess

/**
 * Exact duplicate-letter-safe Wordle evaluator and crossword feedback helpers.
 */
object WordleEvaluator {

    /**
     * Two-pass Wordle evaluation:
     * Pass 1 locks exact positional matches (CORRECT) and consumes answer letter counts.
     * Pass 2 assigns PRESENT only while remaining answer count for that character is > 0.
     */
    fun evaluateGuess(guessRaw: String, answerRaw: String): List<LetterFeedback> {
        val guess = guessRaw.uppercase()
        val answer = answerRaw.uppercase()
        val n = minOf(guess.length, answer.length)
        val result = MutableList(n) { LetterFeedback.ABSENT }
        val remaining = mutableMapOf<Char, Int>()

        for (i in 0 until n) {
            if (guess[i] == answer[i]) {
                result[i] = LetterFeedback.CORRECT
            } else {
                remaining[answer[i]] = (remaining[answer[i]] ?: 0) + 1
            }
        }

        for (i in 0 until n) {
            if (result[i] == LetterFeedback.CORRECT) continue
            val ch = guess[i]
            val avail = remaining[ch] ?: 0
            if (avail > 0) {
                result[i] = LetterFeedback.PRESENT
                remaining[ch] = avail - 1
            }
        }
        return result
    }

    /**
     * Computes per-letter keyboard coloring specifically for the active clue word,
     * combining its own checked guess history plus any crossing cells locked green on the grid.
     */
    fun computeKeyboardStates(
        clue: PuzzleClue?,
        history: List<WordGuess>,
        lockedCells: Set<CellKey>,
        puzzle: PuzzleDefinition
    ): Map<Char, LetterFeedback> {
        val states = mutableMapOf<Char, LetterFeedback>()
        if (clue == null) return states

        // Highest priority wins: CORRECT > PRESENT > ABSENT
        fun upgrade(ch: Char, next: LetterFeedback) {
            val current = states[ch] ?: LetterFeedback.NONE
            if (priority(next) > priority(current)) {
                states[ch] = next
            }
        }

        for (attempt in history) {
            attempt.guess.forEachIndexed { idx, ch ->
                if (idx < attempt.feedback.size) {
                    upgrade(ch.uppercaseChar(), attempt.feedback[idx])
                }
            }
        }

        // Any cell locked in this word counts as CORRECT on the keyboard
        for (cell in clue.cells) {
            if (cell in lockedCells) {
                upgrade(puzzle.answerCharAt(cell.row, cell.col), LetterFeedback.CORRECT)
            }
        }

        return states
    }

    private fun priority(fb: LetterFeedback): Int = when (fb) {
        LetterFeedback.NONE -> 0
        LetterFeedback.ABSENT -> 1
        LetterFeedback.PRESENT -> 2
        LetterFeedback.CORRECT -> 3
    }

    /**
     * Returns the persistent feedback color for a cell across all clues in the puzzle.
     * Locked cells are always CORRECT; otherwise checks the latest guess of every clue
     * containing this cell (if the cell still holds that same guessed letter) and returns
     * the highest-priority feedback (CORRECT > PRESENT > ABSENT).
     */
    fun cellHintState(
        cell: CellKey,
        puzzle: PuzzleDefinition,
        currentLetters: Map<CellKey, Char>,
        lockedCells: Set<CellKey>,
        wordHistories: Map<String, List<WordGuess>>
    ): LetterFeedback {
        if (cell in lockedCells) return LetterFeedback.CORRECT
        val typed = currentLetters[cell]?.uppercaseChar() ?: return LetterFeedback.NONE
        var best = LetterFeedback.NONE
        for (clue in puzzle.clues) {
            if (!clue.contains(cell)) continue
            val latest = wordHistories[clue.wordKey]?.lastOrNull() ?: continue
            val idx = clue.cells.indexOf(cell)
            if (idx !in latest.guess.indices || idx !in latest.feedback.indices) continue
            if (latest.guess[idx].uppercaseChar() == typed) {
                val fb = latest.feedback[idx]
                if (priority(fb) > priority(best)) {
                    best = fb
                }
            }
        }
        return best
    }

    /**
     * Generates a crisp Wordle x Mini shareable emoji card.
     */
    fun buildShareCard(
        puzzle: PuzzleDefinition,
        won: Boolean,
        checksUsed: Int,
        elapsedSeconds: Int,
        isZen: Boolean,
        lockedCells: Set<CellKey>,
        hintsUsed: Int,
        isBlind: Boolean = false
    ): String {
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        val timeStr = String.format("%d:%02d", mins, secs)
        val blindSuffix = if (isBlind) " · Blind" else ""
        val scoreStr = when {
            isZen && won -> "$checksUsed checks (Zen)$blindSuffix"
            won -> "$checksUsed/${puzzle.maxChecks} checks$blindSuffix"
            else -> "X/${puzzle.maxChecks} checks$blindSuffix"
        }
        val sb = StringBuilder()
        sb.appendLine("Gridle #${puzzle.id} · ${puzzle.title}")
        sb.appendLine("$scoreStr · $timeStr")
        sb.appendLine()
        for (r in 0 until puzzle.size) {
            for (c in 0 until puzzle.size) {
                val key = CellKey(r, c)
                val ch = when {
                    puzzle.isBlack(r, c) -> "⬛"
                    key in lockedCells -> "🟩"
                    else -> "⬜"
                }
                sb.append(ch)
            }
            if (r < puzzle.size - 1) sb.appendLine()
        }
        return sb.toString()
    }
}
