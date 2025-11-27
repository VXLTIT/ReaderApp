package com.example.readerapp.data.repository

import com.example.readerapp.data.database.BookCollectionDao
import com.example.readerapp.data.database.CollectionDao
import com.example.readerapp.data.model.BookCollection
import com.example.readerapp.data.model.Collection

class CollectionRepository(
    private val collectionDao: CollectionDao,
    private val bookCollectionDao: BookCollectionDao
) {

    fun observeCollections() = collectionDao.observeAll()

    fun observeCollectionsOfBook(bookId: Long) =
        collectionDao.observeCollectionsOfBook(bookId)

    suspend fun addCollection(c: Collection): Long =
        collectionDao.insert(c)

    suspend fun addBookToCollection(bookId: Long, collectionId: Long, sortOrder: Int?) =
        bookCollectionDao.insert(BookCollection(bookId, collectionId, sortOrder))

    suspend fun removeBookFromCollection(bookId: Long) =
        bookCollectionDao.deleteForBook(bookId)
}