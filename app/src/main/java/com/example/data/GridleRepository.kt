package com.example.data

import com.example.data.local.AppPreferencesEntity
import com.example.data.local.GridleDao
import com.example.data.local.PuzzleProgressEntity
import com.example.data.model.CellKey
import com.example.data.model.GameStats
import com.example.data.model.LetterFeedback
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import com.example.data.model.WordGuess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class SavedPuzzleState(
    val puzzleId: Int,
    val gridLetters: Map<CellKey, Char>,
    val lockedCells: Set<CellKey>,
    val wordHistories: Map<String, List<WordGuess>>,
    val checksUsed: Int,
    val hintsUsed: Int,
    val elapsedSeconds: Int,
    val status: PuzzleStatus,
    val completedAtEpochMs: Long,
    val isZenSession: Boolean
)

class GridleRepository(private val dao: GridleDao) {

    val allPuzzles: List<PuzzleDefinition> = PuzzleCatalog.puzzles

    val allSavedProgress: Flow<Map<Int, SavedPuzzleState>> =
        dao.observeAllProgress().map { entities ->
            entities.associate { it.puzzleId to entityToState(it) }
        }

    val preferences: Flow<AppPreferencesEntity> =
        dao.observePreferences().map { it ?: AppPreferencesEntity() }

    suspend fun getSavedProgress(puzzleId: Int): SavedPuzzleState? {
        return dao.getProgress(puzzleId)?.let(::entityToState)
    }

    suspend fun saveProgress(state: SavedPuzzleState) {
        dao.upsertProgress(stateToEntity(state))
    }

    suspend fun deleteProgress(puzzleId: Int) {
        dao.deleteProgress(puzzleId)
    }

    suspend fun clearAllProgress() {
        dao.clearAllProgress()
    }

    suspend fun getPreferencesOnce(): AppPreferencesEntity {
        return dao.getPreferences() ?: AppPreferencesEntity()
    }

    suspend fun updatePreferences(transform: (AppPreferencesEntity) -> AppPreferencesEntity) {
        val current = getPreferencesOnce()
        dao.upsertPreferences(transform(current))
    }

    fun computeStats(progressMap: Map<Int, SavedPuzzleState>): GameStats {
        val finished = progressMap.values
            .filter {
                it.status == PuzzleStatus.WON ||
                    it.status == PuzzleStatus.LOST ||
                    it.status == PuzzleStatus.GAVE_UP
            }
            .filter { !it.isZenSession }
            .filter { it.completedAtEpochMs >= PuzzleCatalog.STATS_RESET_EPOCH_MS }
            .sortedBy { it.completedAtEpochMs }

        val played = finished.size
        val wonList = finished.filter { it.status == PuzzleStatus.WON }
        val won = wonList.size

        var currentStreak = 0
        var maxStreak = 0
        var running = 0
        for (item in finished) {
            if (item.status == PuzzleStatus.WON) {
                running++
                if (running > maxStreak) maxStreak = running
            } else {
                running = 0
            }
        }
        currentStreak = running

        val fastest = wonList.minOfOrNull { it.elapsedSeconds }

        val buckets = linkedMapOf(
            "0" to 0,
            "1" to 0,
            "2" to 0,
            "3+" to 0
        )
        for (w in wonList) {
            val key = when (w.checksUsed) {
                0 -> "0"
                1 -> "1"
                2 -> "2"
                else -> "3+"
            }
            buckets[key] = (buckets[key] ?: 0) + 1
        }

        return GameStats(
            played = played,
            won = won,
            currentStreak = currentStreak,
            maxStreak = maxStreak,
            fastestSeconds = fastest,
            checkDistribution = buckets
        )
    }

    private fun stateToEntity(state: SavedPuzzleState): PuzzleProgressEntity {
        val gridJson = JSONObject().apply {
            state.gridLetters.forEach { (cell, ch) ->
                put("${cell.row}_${cell.col}", ch.toString())
            }
        }.toString()

        val lockedJson = JSONArray().apply {
            state.lockedCells.forEach { cell ->
                put("${cell.row}_${cell.col}")
            }
        }.toString()

        val historyJson = JSONObject().apply {
            state.wordHistories.forEach { (wordKey, attempts) ->
                val arr = JSONArray()
                attempts.forEach { attempt ->
                    val obj = JSONObject()
                    obj.put("g", attempt.guess)
                    obj.put("f", attempt.feedback.joinToString(",") { it.name })
                    arr.put(obj)
                }
                put(wordKey, arr)
            }
        }.toString()

        return PuzzleProgressEntity(
            puzzleId = state.puzzleId,
            gridLettersJson = gridJson,
            lockedCellsJson = lockedJson,
            wordHistoriesJson = historyJson,
            checksUsed = state.checksUsed,
            hintsUsed = state.hintsUsed,
            elapsedSeconds = state.elapsedSeconds,
            status = state.status.name,
            completedAtEpochMs = state.completedAtEpochMs,
            isZenSession = state.isZenSession
        )
    }

    private fun entityToState(entity: PuzzleProgressEntity): SavedPuzzleState {
        val gridLetters = mutableMapOf<CellKey, Char>()
        runCatching {
            val obj = JSONObject(entity.gridLettersJson)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val parts = k.split("_")
                val value = obj.getString(k)
                if (parts.size == 2 && value.isNotEmpty()) {
                    gridLetters[CellKey(parts[0].toInt(), parts[1].toInt())] = value[0].uppercaseChar()
                }
            }
        }

        val lockedCells = mutableSetOf<CellKey>()
        runCatching {
            val arr = JSONArray(entity.lockedCellsJson)
            for (i in 0 until arr.length()) {
                val parts = arr.getString(i).split("_")
                if (parts.size == 2) {
                    lockedCells.add(CellKey(parts[0].toInt(), parts[1].toInt()))
                }
            }
        }

        val histories = mutableMapOf<String, List<WordGuess>>()
        runCatching {
            val obj = JSONObject(entity.wordHistoriesJson)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val wordKey = keys.next()
                val arr = obj.getJSONArray(wordKey)
                val list = mutableListOf<WordGuess>()
                for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    val g = item.getString("g")
                    val fbNames = item.getString("f").split(",")
                        .filter { it.isNotBlank() }
                        .map { name ->
                            runCatching { LetterFeedback.valueOf(name) }
                                .getOrDefault(LetterFeedback.ABSENT)
                        }
                    list.add(WordGuess(g, fbNames))
                }
                histories[wordKey] = list
            }
        }

        val status = runCatching { PuzzleStatus.valueOf(entity.status) }
            .getOrDefault(PuzzleStatus.IN_PROGRESS)

        return SavedPuzzleState(
            puzzleId = entity.puzzleId,
            gridLetters = gridLetters,
            lockedCells = lockedCells,
            wordHistories = histories,
            checksUsed = entity.checksUsed,
            hintsUsed = entity.hintsUsed,
            elapsedSeconds = entity.elapsedSeconds,
            status = status,
            completedAtEpochMs = entity.completedAtEpochMs,
            isZenSession = entity.isZenSession
        )
    }
}
