package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.OpdsCatalog
import kotlinx.coroutines.flow.Flow

@Dao
interface OpdsCatalogDao {

    @Query("Select * FROM OpdsCatalog")
    fun getAll(): Flow<List<OpdsCatalog>>

    @Query("SELECT * FROM OpdsCatalog WHERE opdsId = :id")
    suspend fun getById(id: Long): OpdsCatalog?

    @Insert
    suspend fun insert(catalog: OpdsCatalog)

    @Update
    suspend fun update(catalog: OpdsCatalog)

    @Delete
    suspend fun delete(catalog: OpdsCatalog)
}