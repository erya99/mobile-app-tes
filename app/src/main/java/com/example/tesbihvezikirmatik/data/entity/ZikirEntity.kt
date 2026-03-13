package com.example.tesbihvezikirmatik.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zikirler")
data class ZikirEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val count: Int,
    val target: Int,
    val date: Long = System.currentTimeMillis()
)