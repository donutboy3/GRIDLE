package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "puzzle_progress")
data class PuzzleProgressEntity(
    @PrimaryKey val puzzleId: Int,
    val gridLettersJson: String,
    val lockedCellsJson: String,
    val wordHistoriesJson: String,
    val checksUsed: Int,
    val hintsUsed: Int,
    val elapsedSeconds: Int,
    val status: String, // "IN_PROGRESS", "WON", "LOST"
    val completedAtEpochMs: Long = 0L,
    val isZenSession: Boolean = false
)

@Entity(tableName = "app_preferences")
data class AppPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val darkTheme: Boolean = false,
    val zenMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val hasSeenTutorial: Boolean = false,
    val currentPuzzleId: Int = 1
)
