package com.example.readerapp.ui.library

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.database.BookWithAuthors
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import com.example.readerapp.domain.model.BookFilter
import com.example.readerapp.domain.model.BookQuery
import com.example.readerapp.domain.model.BookSort
import com.example.readerapp.domain.model.LibraryViewMode
import com.example.readerapp.domain.model.UiBookItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val bookRepository: BookRepository,
) : ViewModel() {
//    val books: Flow<List<UiBookItem>> =
//        bookRepository.observeAllBooksWithAuthors()
//            .map { list ->
//                list.map { item ->
//                    UiBookItem(
//                        book = item.book,
//                        authors = item.authors.joinToString { it.fullName }
//                    )
//                }
//            }
//            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    private val queryFlow = MutableStateFlow(BookQuery())

    val books: Flow<List<UiBookItem>> =
        combine(
            bookRepository.observeAllBooksWithAuthors(),
            queryFlow
        ) { books, query ->
            books
                .filter { book -> applySearch(book, query.search)}
                .filter { book -> applyFilter(book, query.filter)}
                .sortedWith(applySort(query.sort))
                .map { item ->
                    UiBookItem(
                        book = item.book,
                        authors = item.authors.joinToString { it.fullName }
                    )
                }
        }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

//    suspend fun getSearchedBooks(bookName: String): Flow<List<UiBookItem>> {
//        return bookRepository.searchBooksWithAuthors(bookName)
//            .map { list ->
//                list.map { item ->
//                    UiBookItem(
//                        book = item.book,
//                        authors = item.authors.joinToString { it.fullName }
//                    )
//                }
//            }
//            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
//    }

    fun importBook(uri: Uri) {
        viewModelScope.launch {
            bookRepository.importBook(uri)
        }
    }

    suspend fun renameBook(book: Book, title: String) {
        bookRepository.updateBook(book.copy(
            title = title
        ))
    }

    suspend fun deleteBook(book: Book) {
        bookRepository.deleteBookFull(book.bookId)
    }

    suspend fun getBookElementIndex(bookId: Long): Int {
        return books.first().indexOfFirst { it.book.bookId == bookId }
    }

    private val _viewMode = MutableLiveData(LibraryViewMode.LIST)
    val viewMode: LiveData<LibraryViewMode> = _viewMode

    fun setViewMode(mode: LibraryViewMode) {
        _viewMode.value = mode
    }

    fun updateSearch(text: String) {
        queryFlow.update { it.copy(search = text) }
    }

    fun updateFilter(filter: BookFilter) {
        queryFlow.update { it.copy(filter = filter) }
    }

    fun updateSort(sort: BookSort) {
        queryFlow.update { it.copy(sort = sort) }
    }

    private fun applySearch(book: BookWithAuthors, search: String): Boolean {
        if (search.isBlank()) return true

        return book.book.title.contains(search, ignoreCase = true)
                //book.authors.fullName.contains(search, ignoreCase = true) // TODO implement this check
    }

    private fun applyFilter(book: BookWithAuthors, filter: BookFilter): Boolean {
        return when (filter) {
            BookFilter.ALL -> true
            BookFilter.FAVORITES -> true // TODO REDO FILTER
        }
    }

    private fun applySort(sort: BookSort): Comparator<BookWithAuthors> {
        return when (sort) {
            BookSort.TITLE_ASC -> compareBy { it.book.title }
            BookSort.TITLE_DESC -> compareByDescending { it.book.title }
            else -> compareBy { it.book.title } // TODO REDO SORT By another variant
        }
    }
}