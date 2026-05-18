package com.example.readerapp.ui.mainpage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.CollectionRepository
import com.example.readerapp.data.repository.ReadingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class MainPageViewModel  @Inject constructor(
    private val bookRepository: BookRepository,
    private val collectionRepository: CollectionRepository,
    private val readingRepository: ReadingRepository
) : ViewModel() {
    val recentBooks: StateFlow<List<Book>> =
        bookRepository.getRecentBooks()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

    val readingTimeToday: StateFlow<Long> = flow {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        val endOfDay = System.currentTimeMillis()

        readingRepository.getDailyStats(startOfDay, endOfDay).collect { stats ->
            emit(stats.sumOf { it.dailyTotal })
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

}