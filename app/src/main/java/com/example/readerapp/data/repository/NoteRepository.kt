package com.example.readerapp.data.repository

import com.example.readerapp.data.database.HighlightColorDao
import com.example.readerapp.data.database.NoteDao
import com.example.readerapp.data.model.HighlightColor
import com.example.readerapp.data.model.Note

class NoteRepository(
    private val noteDao: NoteDao,
) {

    fun observeNotesOfBook(bookId: Long) =
        noteDao.observeByBook(bookId)

    suspend fun addNote(note: Note): Long =
        noteDao.insert(note)

    suspend fun deleteNote(note: Note) =
        noteDao.delete(note)


}