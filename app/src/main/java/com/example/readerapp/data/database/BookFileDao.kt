package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.BookFile

import kotlinx.coroutines.flow.Flow
@Dao
interface BookFileDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(file: BookFile): Long

    @Query("SELECT * FROM BookFile WHERE bookId = :bookId")
    fun observeByBook(bookId: Long): Flow<List<BookFile>>

    @Query("SELECT * FROM BookFile WHERE fileId = :id")
    suspend fun getById(id: Long): BookFile?

    @Delete
    suspend fun delete(file: BookFile)

    @Query("SELECT * FROM BookFile WHERE bookId = :bookId")
    suspend fun getFilesByBookId(bookId: Long): List<BookFile>
    @Query("DELETE FROM BookFile WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: Long)

    @Query("DELETE FROM BookFile WHERE fileId = :fileId")
    suspend fun deleteByFileId(fileId: Long)

    @Query("UPDATE BookFile SET isPrimary = 0 WHERE bookId = :bookId")
    suspend fun clearPrimaryForBook(bookId: Long)

    @Query("UPDATE BookFile SET isPrimary = 1 WHERE fileId = :fileId")
    suspend fun setPrimary(fileId: Long)

    @Query("SELECT * FROM BookFile WHERE fileHash = :hash")
    suspend fun findByHash(hash: String): BookFile?

    @Query("SELECT EXISTS(SELECT 1 FROM BookFile WHERE fileHash = :hash)")
    suspend fun existsByHash(hash: String): Boolean

}