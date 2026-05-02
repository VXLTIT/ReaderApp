package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.readerapp.data.model.BookCollection
import kotlinx.coroutines.flow.Flow
import com.example.readerapp.data.model.Collection
import com.example.readerapp.data.model.Tag

@Dao
interface CollectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(collection: Collection): Long

    @Query("SELECT * FROM Collection ORDER BY `order` ASC")
    fun observeAll(): Flow<List<Collection>>

    @Transaction
    @Query("""
        SELECT * FROM Collection
        INNER JOIN BookCollection ON Collection.collectionId = BookCollection.collectionId
        WHERE BookCollection.bookId = :bookId
        ORDER BY Collection.name
    """)
    fun observeCollectionsOfBook(bookId: Long): Flow<List<Collection>>

    @Query("UPDATE Collection SET `order` = :order WHERE collectionId = :id")
    suspend fun updateCollectionOrder(id: Long, order: Int)

    @Delete
    suspend fun deleteCollection(collection: Collection)

    @Update
    suspend fun updateCollection(collection: Collection)
}