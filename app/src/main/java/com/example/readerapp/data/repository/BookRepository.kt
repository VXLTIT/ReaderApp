package com.example.readerapp.data.repository

import com.example.readerapp.data.database.AuthorDao
import com.example.readerapp.data.database.BookAuthorDao
import com.example.readerapp.data.database.BookCollectionDao
import com.example.readerapp.data.database.BookDao
import com.example.readerapp.data.database.BookFileDao
import com.example.readerapp.data.database.BookGenreDao
import com.example.readerapp.data.database.BookTagDao
import com.example.readerapp.data.database.BookmarkDao
import com.example.readerapp.data.database.ChapterDao
import com.example.readerapp.data.database.CollectionDao
import com.example.readerapp.data.database.GenreDao
import com.example.readerapp.data.database.HighlightColorDao
import com.example.readerapp.data.database.NoteDao
import com.example.readerapp.data.database.ReadingProgressDao
import com.example.readerapp.data.database.ReadingSessionDao
import com.example.readerapp.data.database.SeriesDao
import com.example.readerapp.data.database.TagDao
import com.example.readerapp.data.model.Author
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookCollection
import com.example.readerapp.data.model.BookGenre
import com.example.readerapp.data.model.BookTag
import com.example.readerapp.data.model.Bookmark
import com.example.readerapp.data.model.Chapter
import com.example.readerapp.data.model.Note
import com.example.readerapp.data.model.ReadingProgress
import com.example.readerapp.data.model.ReadingSession
import com.example.readerapp.data.model.Series

class BookRepository(
    private val bookDao: BookDao,
    private val bookmarkDao: BookmarkDao,
) {

    fun observeAllBooks() = bookDao.observeAll()
    fun observeBook(bookId: Long) = bookDao.observeFullById(bookId)

    suspend fun getBook(bookId: Long) = bookDao.getById(bookId)
    suspend fun insertBook(book: Book) = bookDao.insert(book)
    suspend fun updateBook(book: Book) = bookDao.update(book)
    suspend fun deleteBook(book: Book) = bookDao.delete(book)


}