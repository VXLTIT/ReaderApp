package com.example.readerapp.data.repository

import com.example.readerapp.data.database.ReadingProgressDao
import com.example.readerapp.data.database.ReadingSessionDao
import com.example.readerapp.data.model.DailyStat
import com.example.readerapp.data.model.ReadingProgress
import com.example.readerapp.data.model.ReadingSession
import com.example.readerapp.data.model.ReadingTimeEntry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadingRepository @Inject constructor (
    private val readingProgressDao: ReadingProgressDao,
    private val readingSessionDao: ReadingSessionDao

) {
    fun observeProgress(bookId: Long): Flow<ReadingProgress?> =
        readingProgressDao.observeProgressForBook(bookId)

    suspend fun getProgressForBook(bookId: Long): ReadingProgress? =
        readingProgressDao.getProgressForBook(bookId)

    suspend fun setProgress(progress: ReadingProgress) =
        readingProgressDao.insert(progress)

    suspend fun deleteProgressByBook(bookId: Long) =
        readingProgressDao.deleteProgressForBook(bookId)

    fun observeSessions(bookId: Long): Flow<List<ReadingSession>> =
        readingSessionDao.observeByBook(bookId)

    fun getAllReadingTimeByBooks(): Flow<List<ReadingTimeEntry>> =
        readingSessionDao.getReadingTimeByBooks()

    suspend fun addSession(session: ReadingSession) =
        readingSessionDao.insert(session)

    suspend fun deleteSessionByBook(bookId: Long) =
        readingSessionDao.deleteByBookId(bookId)

    fun getAllReadingTimeByBooksForPeriod(fromTime: Long, toTime: Long): Flow<List<ReadingTimeEntry>> =
        readingSessionDao.getReadingTimeByBooksForPeriod(fromTime, toTime)

    fun getDailyStats(start: Long, end: Long): Flow<List<DailyStat>> {
        return readingSessionDao.getDailyStatsForChart(start, end)
    }
}