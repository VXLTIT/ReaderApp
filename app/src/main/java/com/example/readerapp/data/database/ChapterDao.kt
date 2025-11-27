package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.readerapp.data.model.Chapter
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<Chapter>)

    @Query("SELECT * FROM Chapter WHERE bookId = :bookId ORDER BY chapterIndex ASC")
    fun observeByBook(bookId: Long): Flow<List<Chapter>>

    @Query("DELETE FROM Chapter WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: Long)
}