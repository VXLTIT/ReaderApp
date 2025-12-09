package com.example.readerapp.ui.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import com.example.readerapp.domain.model.UiBookItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val bookRepository: BookRepository,
) : ViewModel() {
    val books: Flow<List<UiBookItem>> =
        bookRepository.observeAllBooks() // Flow<List<Book>>
            .flatMapLatest { books ->
                combine(
                    books.map { book ->
                        bookRepository.observeAuthorsOfBook(book.bookId)
                            .map { authors ->
                                UiBookItem(
                                    book = book,
                                    authors = authors.joinToString { it.fullName }
                                )
                            }
                    }
                ) { items -> items.toList() }
            }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    suspend fun getSearchedBooks(bookName: String): Flow<List<UiBookItem>> {
        return bookRepository.searchBooksByName(bookName)
            .flatMapLatest { books ->
            combine(
                books.map { book ->
                    bookRepository.observeAuthorsOfBook(book.bookId)
                        .map { authors ->
                            UiBookItem(
                                book = book,
                                authors = authors.joinToString { it.fullName }
                            )
                        }
                }
            ) { items -> items.toList() }
        }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    public fun importBook(uri: Uri) {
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
}