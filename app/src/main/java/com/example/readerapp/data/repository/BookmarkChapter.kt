package com.example.readerapp.data.repository

import com.example.readerapp.data.database.BookmarkDao
import com.example.readerapp.data.model.Bookmark


class BookmarkChapter(
    private val bookmarkDao: BookmarkDao,
) {
    fun observeBookmarks(bookId: Long) =
        bookmarkDao.observeByBook(bookId)
    suspend fun addBookmark(bookmark: Bookmark) =
        bookmarkDao.insert(bookmark)
    suspend fun deleteBookmark(bookmark: Bookmark) =
        bookmarkDao.delete(bookmark)
}