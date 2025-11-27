package com.example.readerapp.data.repository

import com.example.readerapp.data.database.ChapterDao
import com.example.readerapp.data.model.Chapter
import kotlinx.coroutines.flow.Flow

class ChapterRepository(
    private val chapterDao: ChapterDao
) {
    fun observeChapters(bookId: Long): Flow<List<Chapter>> =
        chapterDao.observeByBook(bookId)

    suspend fun insertChapters(chapters: List<Chapter>) =
        chapterDao.insertAll(chapters)

    suspend fun deleteByBook(bookId: Long) =
        chapterDao.deleteForBook(bookId)
}