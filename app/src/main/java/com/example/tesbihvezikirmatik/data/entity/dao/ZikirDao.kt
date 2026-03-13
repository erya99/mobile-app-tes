package com.example.tesbihvezikirmatik.data.dao

import androidx.room.*
import com.example.tesbihvezikirmatik.data.entity.ZikirEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ZikirDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikir(zikir: ZikirEntity)

    @Query("SELECT * FROM zikirler ORDER BY id DESC LIMIT 1")
    fun getLastZikir(): Flow<ZikirEntity?>

    @Query("SELECT * FROM zikirler ORDER BY date DESC")
    fun getAllZikirler(): Flow<List<ZikirEntity>>
}