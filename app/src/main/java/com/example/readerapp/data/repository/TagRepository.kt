package com.example.readerapp.data.repository

import com.example.readerapp.data.database.BookTagDao
import com.example.readerapp.data.database.TagDao
import com.example.readerapp.data.model.BookTag
import com.example.readerapp.data.model.Tag

class TagRepository(
    private val tagDao: TagDao,
    private val bookTagDao: BookTagDao
) {

    fun observeTagsOfBook(bookId: Long) =
        tagDao.observeTagsOfBook(bookId)

    suspend fun addTag(tag: Tag): Long =
        tagDao.insert(tag)

    suspend fun addTagToBook(bookId: Long, tagId: Long) =
        bookTagDao.insert(BookTag(bookId, tagId))

    suspend fun removeTagFromBook(bookId: Long) =
        bookTagDao.deleteForBook(bookId)
}