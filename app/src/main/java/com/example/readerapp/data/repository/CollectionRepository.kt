package com.example.readerapp.data.repository

import com.example.readerapp.data.database.BookCollectionDao
import com.example.readerapp.data.database.CollectionDao
import com.example.readerapp.data.model.BookCollection
import com.example.readerapp.data.model.Collection
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CollectionRepository @Inject constructor(
    private val collectionDao: CollectionDao,
    private val bookCollectionDao: BookCollectionDao
) {

    fun observeCollections() = collectionDao.observeAll()

    fun observeCollectionsOfBook(bookId: Long) =
        collectionDao.observeCollectionsOfBook(bookId)

    suspend fun addCollection(c: Collection): Long =
        collectionDao.insert(c)

    suspend fun deleteCollection(c: Collection) =
        collectionDao.deleteCollection(c)

    suspend fun updateCollection(c: Collection) =
        collectionDao.updateCollection(c)

    suspend fun addBookToCollection(bookId: Long, collectionId: Long, sortOrder: Int?) =
        bookCollectionDao.insert(BookCollection(bookId, collectionId, sortOrder))

    suspend fun removeBookFromCollection(bookId: Long) =
        bookCollectionDao.deleteForBook(bookId)

    suspend fun setBookCollection(bookId: Long, collectionId: Long) {
        val list = observeCollectionsOfBook(bookId).first()

        if (list.isNotEmpty()) {
            removeBookFromCollection(bookId)
        }

        addBookToCollection(bookId, collectionId, null)
    }
    suspend fun updateCollectionsOrder(id: Int, order: Int) {
        collectionDao.updateCollectionOrder(id.toLong(), order)
    }

}