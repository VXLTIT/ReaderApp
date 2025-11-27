package com.example.readerapp.data.repository

import com.example.readerapp.data.database.ReadingSessionDao
import com.example.readerapp.data.model.ReadingSession
import kotlinx.coroutines.flow.Flow

class ReadingSessionRepository(
    private val readingSessionDao: ReadingSessionDao
) {
    fun observeSessions(bookId: Long): Flow<List<ReadingSession>> =
        readingSessionDao.observeByBook(bookId)

    suspend fun addSession(session: ReadingSession) =
        readingSessionDao.insert(session)

    suspend fun deleteByBook(bookId: Long) =
        readingSessionDao.deleteByBookId(bookId)
}