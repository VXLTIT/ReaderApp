package com.example.readerapp.data.repository

import com.example.readerapp.data.database.AuthorDao
import com.example.readerapp.data.database.BookAuthorDao
import com.example.readerapp.data.model.Author
import com.example.readerapp.data.model.BookAuthor

class AuthorRepository(
    private val authorDao: AuthorDao,
    private val bookAuthorDao: BookAuthorDao
) {

    fun observeAuthorsOfBook(bookId: Long) =
        authorDao.observeByBook(bookId)

    suspend fun addAuthor(author: Author): Long =
        authorDao.insert(author)

    suspend fun linkAuthorToBook(bookId: Long, authorId: Long) =
        bookAuthorDao.insert(BookAuthor(bookId, authorId))

    suspend fun unlinkAuthor(bookId: Long) =
        bookAuthorDao.deleteForBook(bookId)
}