package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.readerapp.data.model.HighlightColor
import kotlinx.coroutines.flow.Flow

@Dao
interface HighlightColorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(color: HighlightColor): Long

    @Update
    suspend fun update(color: HighlightColor)

    @Delete
    suspend fun delete(color: HighlightColor)

    @Query("SELECT * FROM HighlightColor WHERE colorId = :id")
    suspend fun getColorById(id: Long): HighlightColor?

    @Query("SELECT * FROM HighlightColor ORDER BY name")
    fun observeAll(): Flow<List<HighlightColor>>
}