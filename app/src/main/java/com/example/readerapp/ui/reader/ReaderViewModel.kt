package com.example.readerapp.ui.reader

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.ReadingRepository
import com.example.readerapp.domain.ReadingTimeTracker
import com.example.readerapp.data.model.ReadingSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val readingRepository: ReadingRepository
) : ViewModel() {

    private val readingTracker = ReadingTimeTracker()
    val toggleToolbarEvent = MutableLiveData<Unit>()
    private var bookId: Long = 0L

    suspend fun getFormatByBookId(bookId: Long): BookFormat {
        val format = bookRepository.observeFiles(bookId)
            .first()
            .first()
            .format

        return BookFormat.fromExtension(format)!!
    }

    fun startSession() {
        readingTracker.startTracking()
    }

    suspend fun endSession() {
        val startTime = readingTracker.getSessionStart()
        val endTime = readingTracker.endTracking()
        saveSession(
            startTime,
            endTime
        )
    }

    suspend fun saveSession(start: Long, end: Long) {
        val session= ReadingSession(
            bookId = bookId,
            startTime = start,
            endTime = end
        )
        readingRepository.addSession(session)
    }

    public fun setBookId(bookId: Long) {
        this.bookId = bookId
    }


}