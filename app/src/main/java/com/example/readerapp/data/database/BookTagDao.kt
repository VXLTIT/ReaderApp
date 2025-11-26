package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.BookTag

@Dao
interface BookTagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(bookTag: BookTag)

    @Query("DELETE FROM BookTag WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: Long)
}