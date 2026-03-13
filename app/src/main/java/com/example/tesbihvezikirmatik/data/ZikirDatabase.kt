package com.example.tesbihvezikirmatik.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.tesbihvezikirmatik.data.dao.ZikirDao
import com.example.tesbihvezikirmatik.data.entity.ZikirEntity

@Database(entities = [ZikirEntity::class], version = 1)
abstract class ZikirDatabase : RoomDatabase() {
    abstract fun zikirDao(): ZikirDao

    companion object {
        @Volatile
        private var INSTANCE: ZikirDatabase? = null

        fun getDatabase(context: Context): ZikirDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ZikirDatabase::class.java,
                    "zikir_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}