package com.example

import com.example.data.PuzzleCatalog
import com.example.data.model.LetterFeedback
import com.example.game.WordleEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class GridleLogicTest {

    @Test
    fun evaluateGuess_handlesDuplicateLettersCorrectly() {
        // Answer has one 'E' at index 4; guess has two 'E's at 0 and 4
        val result = WordleEvaluator.evaluateGuess("EERIE", "GRAVE")
        assertEquals(
            listOf(
                LetterFeedback.ABSENT,
                LetterFeedback.ABSENT,
                LetterFeedback.PRESENT,
                LetterFeedback.ABSENT,
                LetterFeedback.CORRECT
            ),
            result
        )
    }

    @Test
    fun evaluateGuess_allCorrect() {
        val result = WordleEvaluator.evaluateGuess("ALARM", "ALARM")
        assertTrue(result.all { it == LetterFeedback.CORRECT })
    }

    @Test
    fun allFourteenPuzzles_haveExactCluesAndNoFallbacks() {
        assertEquals(14, PuzzleCatalog.puzzles.size)
        for (puzzle in PuzzleCatalog.puzzles) {
            assertEquals("Puzzle ${puzzle.id} should allow 3 wrong checks", 3, puzzle.maxChecks)
            assertTrue("Puzzle ${puzzle.id} difficulty level must be 1..7", puzzle.difficultyLevel in 1..7)
            assertTrue("Puzzle ${puzzle.id} should have clues", puzzle.clues.size >= 8)
            val answers = puzzle.clues.map { it.answer }
            assertEquals("Puzzle ${puzzle.id} has duplicate answers", answers.size, answers.toSet().size)
            for (clue in puzzle.clues) {
                assertFalse(
                    "Puzzle ${puzzle.id} clue ${clue.wordKey} is using fallback text!",
                    clue.clueText.startsWith("Clue for ")
                )
            }
            for (cell in puzzle.whiteCells) {
                assertTrue(
                    "Puzzle ${puzzle.id} cell $cell uncovered",
                    puzzle.clues.any { it.contains(cell) }
                )
            }
        }
    }

    @Test
    fun dailySchedule_mondayEasiest_sundayHardest_andPublishesOnePerDay() {
        // Check 2 puzzles per difficulty level 1..7
        for (level in 1..7) {
            assertEquals(2, PuzzleCatalog.puzzles.count { it.difficultyLevel == level })
        }

        val monday = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 14, 12, 0, 0) }
        val sunday = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 20, 12, 0, 0) }
        val nextMon = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 21, 12, 0, 0) }

        val monOffset = PuzzleCatalog.daysSinceLaunch(monday)
        val sunOffset = PuzzleCatalog.daysSinceLaunch(sunday)
        val nextMonOffset = PuzzleCatalog.daysSinceLaunch(nextMon)

        assertEquals(0, monOffset)
        assertEquals(6, sunOffset)
        assertEquals(7, nextMonOffset)

        assertEquals(1, PuzzleCatalog.getTodayPuzzle(monOffset).difficultyLevel)
        assertEquals("Monday", PuzzleCatalog.getTodayPuzzle(monOffset).dayOfWeekName)
        assertEquals(7, PuzzleCatalog.getTodayPuzzle(sunOffset).difficultyLevel)
        assertEquals("Sunday", PuzzleCatalog.getTodayPuzzle(sunOffset).dayOfWeekName)
        assertEquals(1, PuzzleCatalog.getTodayPuzzle(nextMonOffset).difficultyLevel)

        // Only 7 puzzles published by Sunday Dec 20 (week 2 remains locked)
        assertEquals(7, PuzzleCatalog.publishedPuzzles(sunOffset).size)
        assertTrue(PuzzleCatalog.isPublished(PuzzleCatalog.puzzles[6], sunOffset))
        assertFalse(PuzzleCatalog.isPublished(PuzzleCatalog.puzzles[7], sunOffset))
        assertTrue(PuzzleCatalog.isPublished(PuzzleCatalog.puzzles[7], nextMonOffset))
    }

    @Test
    fun cellHintState_retainsGreyAndYellowFeedbackAfterDeselectOrClueSwitch() {
        val matinee = PuzzleCatalog.getPuzzleById(7) // 2D = UPON
        val clue2D = matinee.getClue("2D")!!
        val guess = "UPYN"
        val feedbacks = WordleEvaluator.evaluateGuess(guess, clue2D.answer)
        val cellY = clue2D.cells[2] // row=2, col=1 ('Y')

        val letters = clue2D.cells.mapIndexed { idx, cell -> cell to guess[idx] }.toMap()
        val locked = setOf(clue2D.cells[0], clue2D.cells[1], clue2D.cells[3])
        val histories = mapOf("2D" to listOf(com.example.data.model.WordGuess(guess, feedbacks)))

        // Even with no active clue or a different clue selected, 'Y' stays ABSENT (grey)
        assertEquals(
            LetterFeedback.ABSENT,
            WordleEvaluator.cellHintState(cellY, matinee, letters, locked, histories)
        )
        // Once the player replaces 'Y' with a new letter, tint clears back to NONE
        val updatedLetters = letters.toMutableMap().apply { this[cellY] = 'O' }
        assertEquals(
            LetterFeedback.NONE,
            WordleEvaluator.cellHintState(cellY, matinee, updatedLetters, locked, histories)
        )
    }
}
