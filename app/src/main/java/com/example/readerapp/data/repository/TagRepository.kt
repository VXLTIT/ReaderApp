package com.example.readerapp.data.repository

import com.example.readerapp.data.database.BookTagDao
import com.example.readerapp.data.database.TagDao
import com.example.readerapp.data.model.BookTag
import com.example.readerapp.data.model.Tag
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TagRepository @Inject constructor(
    private val tagDao: TagDao,
    private val bookTagDao: BookTagDao
) {

    fun observeAllTags() = tagDao.observeAllTags()

    fun observeTagsOfBook(bookId: Long) =
        tagDao.observeTagsOfBook(bookId)

    suspend fun addTag(tag: Tag): Long =
        tagDao.insertTag(tag)

    suspend fun addTagToBook(bookId: Long, tagId: Long) =
        bookTagDao.insert(BookTag(bookId, tagId))

    suspend fun removeTagFromBook(bookId: Long, tagId: Long) =
        bookTagDao.deleteTagFromBook(bookId, tagId)

    suspend fun removeTag(tag: Tag) =
        tagDao.deleteTag(tag)
}