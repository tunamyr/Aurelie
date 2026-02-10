package com.aurelie.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_table")
data class MoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val moodName: String,
    val moodScore: Int, // 1-5 arası puan
    val date: Long,
    val note: String
)