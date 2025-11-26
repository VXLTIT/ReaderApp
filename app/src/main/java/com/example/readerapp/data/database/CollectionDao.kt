package com.example.readerapp.data.database

import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.example.readerapp.data.model.Collection


interface CollectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(collection: Collection): Long

    @Query("SELECT * FROM Collection ORDER BY name")
    fun observeAll(): Flow<List<Collection>>
}