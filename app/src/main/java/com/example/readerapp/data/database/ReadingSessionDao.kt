package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.ReadingSession
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ReadingSession): Long

    @Query("DELETE FROM ReadingSession WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: Long)

    @Query("SELECT * FROM ReadingSession WHERE bookId = :bookId ORDER BY startTime DESC")
    fun observeByBook(bookId: Long): Flow<List<ReadingSession>>
}