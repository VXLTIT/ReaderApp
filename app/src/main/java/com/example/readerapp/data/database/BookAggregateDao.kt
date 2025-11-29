package com.example.readerapp.data.database

import androidx.room.Dao
import androidx.room.Transaction

import com.example.readerapp.data.database.BookDao
import com.example.readerapp.data.database.BookFileDao
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookFile

// TODO do with this class something

@Dao
abstract class BookAggregateDao(
    private val bookDao: BookDao,
    private val bookFileDao: BookFileDao
) {

//    @Transaction
//    open suspend fun insertBook(
//        book: Book,
//        file: BookFile
//    ) {
//        val bookId = bookDao.insert(book)
//        bookFileDao.insert(file)
//    }
}