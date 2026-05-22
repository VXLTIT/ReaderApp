package com.example.readerapp.data.repository

import com.example.readerapp.data.database.ChapterDao
import com.example.readerapp.data.model.Chapter
import kotlinx.coroutines.flow.Flow

class ChapterRepository(
    private val chapterDao: ChapterDao
) {

}