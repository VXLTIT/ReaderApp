package com.example.readerapp.data.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.DailyStat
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

    @Query("""
        SELECT 
            B.bookId AS bookId, 
            COALESCE(B.title, 'Удаленная книга') AS bookTitle, 
            B.coverPath AS coverPath, 
            SUM(S.endTime - S.startTime) AS totalTimeMilliseconds
        FROM ReadingSession S
        LEFT JOIN Book B ON S.bookId = B.bookId
        WHERE S.startTime >= :fromTime AND S.endTime <= :toTime
        GROUP BY B.bookId
        ORDER BY totalTimeMilliseconds DESC
    """)
    fun getReadingTimeByBooksForPeriod(fromTime: Long, toTime: Long): Flow<List<ReadingTimeEntry>>

    @Query("""
        SELECT (CAST(startTime / 86400000 AS INT) * 86400000) as dayTimestamp, SUM(endTime - startTime) as dailyTotal
        FROM ReadingSession
        WHERE startTime >= :fromTime AND endTime <= :toTime
        GROUP BY dayTimestamp
    """)
    fun getDailyStatsForChart(fromTime: Long, toTime: Long): Flow<List<DailyStat>>
}