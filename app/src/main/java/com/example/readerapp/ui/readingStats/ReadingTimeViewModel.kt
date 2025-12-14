package com.example.readerapp.ui.readingStats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.ReadingTimeEntry
import com.example.readerapp.data.repository.ReadingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ReadingTimeViewModel @Inject constructor(
    val readingRepository: ReadingRepository
) : ViewModel() {
    val readingTimeList: StateFlow<List<ReadingTimeEntry>> =
        readingRepository.getAllReadingTimeByBooks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())
}