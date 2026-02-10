package com.aurelie.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Insert
    suspend fun insertMood(mood: MoodEntity)

    @Query("SELECT * FROM mood_table ORDER BY date DESC")
    fun getAllMoods(): Flow<List<MoodEntity>>

    @Delete
    suspend fun deleteMood(mood: MoodEntity)

    @Query("DELETE FROM mood_table")
    suspend fun deleteAllMoods()

    @Update
    suspend fun updateMood(mood: MoodEntity)

}