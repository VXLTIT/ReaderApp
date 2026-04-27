package com.example.readerapp.data.database
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.readerapp.data.model.BookCollection

@Dao
interface BookCollectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookCollection: BookCollection)

    @Query("DELETE FROM BookCollection WHERE bookId = :bookId")
    suspend fun deleteForBook(bookId: Long)

}