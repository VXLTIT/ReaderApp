package com.example.readerapp.ui.readingStats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.DailyStat
import com.example.readerapp.data.model.ReadingTimeEntry
import com.example.readerapp.data.repository.ReadingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

enum class Period { DAY, WEEK, MONTH }

@HiltViewModel
class ReadingTimeViewModel @Inject constructor(
    readingRepository: ReadingRepository
) : ViewModel() {

    private val _dateRange = MutableStateFlow<Pair<Long, Long>>(getDefaultRange())
    val dateRange: StateFlow<Pair<Long, Long>> = _dateRange

    val bookStats: StateFlow<List<ReadingTimeEntry>> = _dateRange
        .flatMapLatest { range ->
            readingRepository.getAllReadingTimeByBooksForPeriod(range.first, range.second)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyStats: StateFlow<List<DailyStat>> = _dateRange
        .flatMapLatest { range -> readingRepository.getDailyStats(range.first, range.second) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setDateRange(start: Long, end: Long) {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = end
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)

        _dateRange.value = Pair(start, calendar.timeInMillis)
    }

    private fun getDefaultRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        val end = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, -6) // Включая сегодня (всего 7 дней)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        val start = cal.timeInMillis
        return Pair(start, end)
    }

    fun setPeriod(period: Period) {
        val calendar = Calendar.getInstance()
        val end = calendar.timeInMillis

        when (period) {
            Period.DAY -> calendar.set(Calendar.HOUR_OF_DAY, 0)
            Period.WEEK -> calendar.add(Calendar.DAY_OF_YEAR, -7)
            Period.MONTH -> calendar.add(Calendar.MONTH, -1)
        }

        val start = calendar.timeInMillis
        setDateRange(start, end)
    }
}