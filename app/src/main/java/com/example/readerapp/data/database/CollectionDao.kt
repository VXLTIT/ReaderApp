package com.example.readerapp.data.database

import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import com.example.readerapp.data.model.Collection
import com.example.readerapp.data.model.Tag


interface CollectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(collection: Collection): Long

    @Query("SELECT * FROM Collection ORDER BY name")
    fun observeAll(): Flow<List<Collection>>

    @Transaction
    @Query("""
        SELECT * FROM Collection
        INNER JOIN BookCollection ON Collection.collectionId = BookCollection.collectionId
        WHERE BookCollection.bookId = :bookId
        ORDER BY Collection.name
    """)
    fun observeCollectionsOfBook(bookId: Long): Flow<List<Tag>>
}