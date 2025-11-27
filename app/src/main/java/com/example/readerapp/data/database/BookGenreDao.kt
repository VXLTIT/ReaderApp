package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.BookGenre


@Dao
interface BookGenreDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(bookGenre: BookGenre)

    @Query("DELETE FROM BookGenre WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: Long)
}
