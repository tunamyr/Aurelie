package com.aurelie.data.repository

import com.aurelie.data.local.MoodDao
import com.aurelie.data.local.MoodEntity
import com.aurelie.data.remote.ApiService
import com.aurelie.data.remote.QuoteModel
import kotlinx.coroutines.flow.Flow

class MoodRepository(private val moodDao: MoodDao, private val apiService: ApiService) {

    val allMoods: Flow<List<MoodEntity>> = moodDao.getAllMoods()

    suspend fun insert(mood: MoodEntity) {
        moodDao.insertMood(mood)
    }

    suspend fun fetchDailyQuote(): QuoteModel {
        return apiService.getRandomQuote()
    }

    suspend fun delete(mood: MoodEntity) {
        moodDao.deleteMood(mood)
    }

    suspend fun clearAll() {
        moodDao.deleteAllMoods()
    }

}