package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.readerapp.data.model.Author
import kotlinx.coroutines.flow.Flow

@Dao
interface AuthorDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(author: Author): Long

    @Delete
    suspend fun delete(author: Author)

    @Query("SELECT * FROM Author WHERE fullName = :name LIMIT 1")
    suspend fun findByName(name: String): Author?

    @Query("SELECT * FROM Author ORDER BY fullName")
    fun observeAll(): Flow<List<Author>>

    @Transaction
    @Query("""
        SELECT * FROM Author 
        INNER JOIN BookAuthor ON Author.authorId = BookAuthor.authorId
        WHERE BookAuthor.bookId = :bookId
        ORDER BY Author.fullName
    """)
    fun observeByBook(bookId: Long): Flow<List<Author>>
}