package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.BookTag

@Dao
interface BookTagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(bookTag: BookTag)

    @Query("DELETE FROM BookTag WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: Long)

    @Query("DELETE FROM BookTag WHERE bookId = :bookId AND tagId = :tagId")
    suspend fun deleteTagFromBook(bookId: Long, tagId: Long)
}