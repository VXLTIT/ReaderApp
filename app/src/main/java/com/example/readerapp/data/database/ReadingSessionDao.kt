package com.example.readerapp.data.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.ReadingDateStatSession
import com.example.readerapp.data.model.ReadingSession
import com.example.readerapp.data.model.ReadingTimeEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ReadingSession): Long

    @Query("DELETE FROM ReadingSession WHERE bookId = :bookId")
    suspend fun deleteByBookId(bookId: Long)

    @Query("SELECT * FROM ReadingSession WHERE bookId = :bookId ORDER BY startTime DESC")
    fun observeByBook(bookId: Long): Flow<List<ReadingSession>>

    @Query("""
    SELECT DATE(startTime) as date, SUM( (endTime - startTime) / 60000 ) as minutes
    FROM ReadingSession
    WHERE bookId = :bookId AND startTime >= :sinceTimestamp
    GROUP BY DATE(startTime)
    ORDER BY date ASC
    """)
    fun getReadingTimeByDay(bookId: Long, sinceTimestamp: Long): LiveData<List<ReadingDateStatSession>>

    @Query("""
    SELECT 
        b.bookId,
        b.title AS bookTitle,
        b.coverPath,
        SUM(rs.endTime - rs.startTime) AS totalTimeMilliseconds
    FROM ReadingSession rs
    JOIN book b ON rs.bookId = b.bookId
    WHERE rs.endTime IS NOT NULL
    GROUP BY b.bookId
    ORDER BY totalTimeMilliseconds DESC
""")
    fun getReadingTimeByBooks(): Flow<List<ReadingTimeEntry>>

    @Query("""
        SELECT * FROM ReadingSession
        WHERE bookId = :bookId
        ORDER BY endTime DESC
        LIMIT 1
    """)
    fun getLastSession(bookId: Long): Flow<ReadingSession?>
}