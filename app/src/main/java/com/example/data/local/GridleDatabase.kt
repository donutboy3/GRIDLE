package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface GridleDao {

    @Query("SELECT * FROM puzzle_progress ORDER BY puzzleId ASC")
    fun observeAllProgress(): Flow<List<PuzzleProgressEntity>>

    @Query("SELECT * FROM puzzle_progress WHERE puzzleId = :puzzleId")
    suspend fun getProgress(puzzleId: Int): PuzzleProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: PuzzleProgressEntity)

    @Query("DELETE FROM puzzle_progress WHERE puzzleId = :puzzleId")
    suspend fun deleteProgress(puzzleId: Int)

    @Query("DELETE FROM puzzle_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM app_preferences WHERE id = 1")
    fun observePreferences(): Flow<AppPreferencesEntity?>

    @Query("SELECT * FROM app_preferences WHERE id = 1")
    suspend fun getPreferences(): AppPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: AppPreferencesEntity)
}

@Database(
    entities = [PuzzleProgressEntity::class, AppPreferencesEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GridleDatabase : RoomDatabase() {
    abstract fun gridleDao(): GridleDao

    companion object {
        @Volatile
        private var INSTANCE: GridleDatabase? = null

        fun getInstance(context: Context): GridleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GridleDatabase::class.java,
                    "gridle_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
