package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.ReadingProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(progress: ReadingProgress): Long

    @Query("SELECT * FROM ReadingProgress WHERE bookId = :bookId")
    fun observeProgressForBook(bookId: Long): Flow<ReadingProgress?>

    @Query("DELETE FROM ReadingProgress WHERE bookId = :bookId")
    suspend fun deleteProgressForBook(bookId: Long)

    @Query("SELECT * FROM ReadingProgress WHERE bookId = :bookId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getProgressForBook(bookId: Long): ReadingProgress?

}