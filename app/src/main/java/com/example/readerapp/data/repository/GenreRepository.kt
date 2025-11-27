package com.example.readerapp.data.repository

import com.example.readerapp.data.database.BookGenreDao
import com.example.readerapp.data.database.GenreDao
import com.example.readerapp.data.model.BookGenre

class GenreRepository (
    private val genreDao: GenreDao,
    private val bookGenreDao: BookGenreDao,
) {
    fun observeGenres() = genreDao.observeAll()
    suspend fun attachGenre(bookId: Long, genreId: Long) =
        bookGenreDao.insert(BookGenre(bookId, genreId))
}