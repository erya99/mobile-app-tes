package com.example.tesbihvezikirmatik.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session_table")
data class Session(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val zikrName: String,
    val completedCount: Int,
    val targetCount: Int,
    val date: Long
)