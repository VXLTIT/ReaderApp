package com.example.readerapp.data.repository

import com.example.readerapp.data.database.BookFileDao
import com.example.readerapp.data.model.BookFile
import kotlinx.coroutines.flow.Flow

class BookFileRepository (
    private val bookFile: BookFileDao
){
    fun observeFiles(bookId: Long): Flow<List<BookFile>> =
        bookFile.observeByBook(bookId)

    suspend fun insert(file: BookFile): Long =
        bookFile.insert(file)

    suspend fun deleteById(fileId: Long) =
        bookFile.deleteByFileId(fileId)

    suspend fun deleteByBook(bookId: Long) =
        bookFile.deleteForBook(bookId)
}