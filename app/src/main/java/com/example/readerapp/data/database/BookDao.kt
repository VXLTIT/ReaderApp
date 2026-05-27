package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookFullInfo
import com.example.readerapp.data.model.BookWithAuthors
import com.example.readerapp.data.model.BookWithSize
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: Book): Long

    @Update
    suspend fun update(book: Book)

    @Delete
    suspend fun delete(book: Book)

    @Query("SELECT * FROM Book WHERE bookId = :id")
    suspend fun getById(id: Long): Book?

    @Query("SELECT * FROM Book ORDER BY title")
    fun observeAll(): Flow<List<Book>>

    // Relations
    @Transaction
    @Query("SELECT * FROM Book WHERE bookId = :id")
    fun observeFullById(id: Long): Flow<BookFullInfo?>

    @Transaction
    @Query("SELECT * FROM Book")
    fun observeAllFullBooks(): Flow<List<BookFullInfo>>

    @Transaction
    @Query("SELECT * FROM Book WHERE bookId= :id")
    suspend fun getFullBookById(id: Long): BookFullInfo

    @Transaction
    @Query("SELECT * FROM Book WHERE title LIKE '%' || :query || '%' ORDER BY title")
    fun search(query: String): Flow<List<Book>>

    @Transaction
    @Query("SELECT * FROM Book")
    fun observeAllBooksWithAuthors(): Flow<List<BookWithAuthors>>

    @Transaction
    @Query("SELECT * FROM Book WHERE title LIKE '%' || :query || '%' ORDER BY title")
    fun searchBooksWithAuthors(query: String): Flow<List<BookWithAuthors>>

    @Query("""
        SELECT b.bookId, b.title, SUM(f.sizeBytes) as sizeBytes
        FROM Book b
        JOIN BookFile f ON b.bookId = f.fileId
        GROUP BY b.bookId
    """)
    fun observeAllBooksWithSize(): Flow<List<BookWithSize>>


    @Query("""
        SELECT b.*
        FROM Book b
        INNER JOIN (
            SELECT bookId, MAX(endTime) as lastRead
            FROM ReadingSession
            WHERE bookId IS NOT NULL
            GROUP BY bookId
        ) rs ON b.bookId = rs.bookId
        ORDER BY rs.lastRead DESC
        LIMIT :limit
    """)
    fun getRecentBooks(limit: Int = 10): Flow<List<Book>>

    @Query("""
        SELECT b.* FROM Book b
        INNER JOIN BookCollection bc ON b.bookId = bc.bookId
        WHERE bc.collectionId = :collectionId
    """)
    fun getBooksByCollection(collectionId: Long): Flow<List<Book>>
}
