package com.example.readerapp.data.database
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.BookAuthor

@Dao
interface BookAuthorDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(bookAuthor: BookAuthor)

    @Query("DELETE FROM BookAuthor WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: Long)
}