package com.example.readerapp.data.repository

import com.example.readerapp.data.database.ReadingProgressDao
import com.example.readerapp.data.model.ReadingProgress
import kotlinx.coroutines.flow.Flow

class ReadingProgressRepository(
    private val readingProgressDao: ReadingProgressDao
) {
    fun observeProgress(bookId: Long): Flow<ReadingProgress?> =
        readingProgressDao.observeProgressForBook(bookId)

    suspend fun setProgress(progress: ReadingProgress) =
        readingProgressDao.insert(progress)

    suspend fun deleteByBook(bookId: Long) =
        readingProgressDao.deleteProgressForBook(bookId)

}