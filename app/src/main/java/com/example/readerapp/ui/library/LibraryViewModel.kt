package com.example.readerapp.ui.library

import android.content.Context
import android.net.Uri
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.BookWithAuthors
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookFullInfo
import com.example.readerapp.data.model.Collection
import com.example.readerapp.data.model.FullBookWithSession
import com.example.readerapp.data.model.Tag
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.CollectionRepository
import com.example.readerapp.data.repository.SettingsRepository
import com.example.readerapp.data.repository.TagRepository
import com.example.readerapp.domain.model.BookFilter
import com.example.readerapp.domain.model.BookQuery
import com.example.readerapp.domain.model.BookSort
import com.example.readerapp.domain.model.LibraryViewMode
import com.example.readerapp.domain.model.UiBookItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.WhileSubscribed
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
    private val collectionRepository: CollectionRepository,
    private val tagRepository: TagRepository,
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    public val queryFlow = MutableStateFlow(BookQuery())

    init {
        viewModelScope.launch {
            val savedMode = settingsRepository.libraryViewMode.first()
            _viewMode.value = savedMode

            val savedSort = settingsRepository.librarySortMode.first()
            queryFlow.update { it.copy(sort = savedSort) }
        }
    }

    val books: Flow<List<UiBookItem>> =
        combine(
            bookRepository.observeBooksFullInfoWithLastSession(),
            queryFlow
        ) { books, query ->
            books
                .filter { book -> applySearch(book, query.search)}
                .filter { book -> applyFilter(book, query.filter)}
                .filter { book -> applyCollection(book, query.collectionId) }
                .filter { applyTags(it, query.selectedTags) }
                .sortedWith(applySort(query.sort))
                .map { item ->
                    UiBookItem(
                        book = item.info.book,
                        authors = item.info.authors.joinToString { it.fullName }
                    )
                }
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collections: Flow<List<Collection>> =
        collectionRepository.observeCollections()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val selectedCollectionId = queryFlow.map { it.collectionId }

    fun importBooks(uris: List<Uri>) {
        viewModelScope.launch {
            uris.forEach { uri ->
                if (isZipFile(uri)) {
                    bookRepository.importZip(uri)
                } else {
                    bookRepository.importBook(uri)
                }
            }
        }
    }

    fun importFolder(folderUri: Uri) {
        viewModelScope.launch {
            bookRepository.importFromFolder(folderUri)
        }
    }

    private fun isZipFile(uri: Uri): Boolean {
        val type = context.contentResolver.getType(uri)
        return type == "application/zip" ||
                type == "application/x-zip-compressed" ||
                uri.path?.endsWith(".zip", true) == true
    }

    val tags: Flow<List<Tag>> = tagRepository.observeAllTags()

    val selectedTagsTemp = MutableStateFlow<Set<Long>>(emptySet())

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
    fun updateSearch(text: String) {
        queryFlow.update { it.copy(search = text) }
    }

    fun updateFilter(filter: BookFilter) {
        queryFlow.update { it.copy(filter = filter) }
    }

    private val _viewMode = MutableLiveData<LibraryViewMode>()
    val viewMode: LiveData<LibraryViewMode> = _viewMode

    fun setViewMode(mode: LibraryViewMode) {
        _viewMode.value = mode
        viewModelScope.launch {
            settingsRepository.setLibraryViewMode(mode)
        }
    }

    fun getCurrentSort(): BookSort = queryFlow.value.sort

    fun updateSort(sort: BookSort) {
        queryFlow.update { it.copy(sort = sort) }
        viewModelScope.launch {
            settingsRepository.setLibrarySortMode(sort)
        }
    }

    fun selectCollection(collectionId: Long?) {
        queryFlow.update { it.copy(collectionId = collectionId) }
    }

    private fun applySearch(item: FullBookWithSession, search: String): Boolean {
        if (search.isBlank()) return true

        return item.info.book.title.contains(search, ignoreCase = true)
                //book.authors.fullName.contains(search, ignoreCase = true) // TODO implement this check
    }

    private fun applyFilter(book: FullBookWithSession, filter: BookFilter): Boolean {
        return when (filter) {
            BookFilter.ALL -> true
            BookFilter.FAVORITES -> true // TODO REDO FILTER
        }
    }

    private fun applyCollection(
        book: FullBookWithSession,
        collectionId: Long?
    ): Boolean {
        if (collectionId == null) return true

        return book.info.collections.any { it.collectionId == collectionId }
    }

    private fun applySort(sort: BookSort): Comparator<FullBookWithSession> {
        return when (sort) {
            BookSort.TITLE_ASC -> compareBy<FullBookWithSession> { it.info.book.title }.thenBy { it.info.book.bookId }
            BookSort.TITLE_DESC -> compareByDescending<FullBookWithSession> { it.info.book.title }.thenBy { it.info.book.bookId }
            BookSort.DATE_ASC -> compareBy<FullBookWithSession> { it.info.files.lastOrNull()?.addedAt ?: 0L }.thenBy { it.info.book.bookId }
            BookSort.DATE_DESC -> compareByDescending<FullBookWithSession> { it.info.files.lastOrNull()?.addedAt ?: 0L }.thenBy { it.info.book.bookId }
            else -> compareBy { it.info.book.title } // TODO REDO SORT By another variant
        }
    }

    suspend fun addCollection(title: String, description: String?) {
        collectionRepository.addCollection(com.example.readerapp.data.model.Collection(
            name = title,
            description = description,
            order = 0
        ))
    }

    suspend fun deleteCollection(collection: Collection) {
        collectionRepository.deleteCollection(collection)
    }

    suspend fun updateCollection(collection: Collection) {
        collectionRepository.updateCollection(collection)
    }

    fun updateCollectionsOrder(list: List<Collection>) {
        viewModelScope.launch {
            list.forEachIndexed { index, collection ->
                collectionRepository.updateCollectionsOrder(collection.collectionId.toInt(), index)
            }
        }
    }

    fun prepareTagSelection() {
        selectedTagsTemp.value = queryFlow.value.selectedTags
    }

    fun toggleTag(tagId: Long) {
        selectedTagsTemp.update { current ->
            if (tagId in current) current - tagId
            else current + tagId
        }
    }

    fun applySelectedTags() {
        queryFlow.update {
            it.copy(selectedTags = selectedTagsTemp.value)
        }
    }

    fun applyTags(book: FullBookWithSession, selectedTags: Set<Long>): Boolean {
        if (selectedTags.isEmpty()) return true

        return book.info.tags.any { it.tagId in selectedTags }
    }

    fun clearTags() {
        selectedTagsTemp.value = emptySet()
        queryFlow.update { it.copy(selectedTags = emptySet()) }
    }

    val hasTagChanges: Flow<Boolean> =
        combine(queryFlow, selectedTagsTemp) { query, temp ->
            query.selectedTags != temp
        }

    fun deleteBookById(bookId: Long) {
        viewModelScope.launch {
            bookRepository.deleteBook(bookRepository.getBookById(bookId)!!)
        }
    }
}