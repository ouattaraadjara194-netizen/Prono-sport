package com.example.data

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
interface MatchPredictionDao {
    @Query("SELECT * FROM match_predictions ORDER BY timestamp DESC")
    fun getAllPredictions(): Flow<List<MatchPrediction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrediction(prediction: MatchPrediction): Long

    @Query("DELETE FROM match_predictions WHERE id = :id")
    suspend fun deletePredictionById(id: Int)

    @Query("DELETE FROM match_predictions")
    suspend fun clearAllPredictions()
}

@Database(entities = [MatchPrediction::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchPredictionDao(): MatchPredictionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "prono_match_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
