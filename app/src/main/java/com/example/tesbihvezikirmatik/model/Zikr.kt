package com.example.tesbihvezikirmatik.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zikr_table")
data class Zikr(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val targetCount: Int,
    val currentCount: Int
)