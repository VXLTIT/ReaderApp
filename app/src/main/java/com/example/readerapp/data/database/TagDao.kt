package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.readerapp.data.model.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: Tag): Long

    @Query("SELECT * FROM Tag ORDER BY name")
    fun observeAllTags(): Flow<List<Tag>>

    @Delete()
    suspend fun deleteTag(tag: Tag)

    @Transaction
    @Query("""
        SELECT * FROM Tag 
        INNER JOIN BookTag ON Tag.tagId = BookTag.tagId
        WHERE BookTag.bookId = :bookId
        ORDER BY Tag.name
    """)
    fun observeTagsOfBook(bookId: Long): Flow<List<Tag>>
}