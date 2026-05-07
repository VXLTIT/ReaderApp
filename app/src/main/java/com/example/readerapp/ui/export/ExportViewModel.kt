package com.example.readerapp.ui.export

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.BookFullInfo
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.CollectionRepository
import com.example.readerapp.data.repository.TagRepository
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.collections.filter

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystemManager: FileSystemManager,
    private val collectionRepository: CollectionRepository,
    private val tagRepository: TagRepository
) : ViewModel() {

    val collections = collectionRepository.observeCollections().asLiveData()
    val tags = tagRepository.observeAllTags().asLiveData()
    private val _filteredBooksCount = MutableLiveData<Int>(0)
    val filteredBooksCount: LiveData<Int> = _filteredBooksCount

    private val _filteredBooksSize = MutableLiveData<Long>(0)
    val filteredBooksSize: LiveData<Long> = _filteredBooksSize

    private val _exportUri = MutableLiveData<Uri?>()
    val exportUri: LiveData<Uri?> = _exportUri

    fun performComplexExport(selectedCollectionIds: Set<Long>, selectedTagIds: Set<Long>) {
        viewModelScope.launch(Dispatchers.IO) {
            val filteredBooks = getFilteredBooks(selectedCollectionIds, selectedTagIds)

            if (filteredBooks.isNotEmpty()) {
                val paths = filteredBooks.mapNotNull { it.files.firstOrNull()?.filePath }
                val uri = fileSystemManager.createZipAndGetUri(paths, "Custom_Export")
                withContext(Dispatchers.Main) {
                    _exportUri.value = uri
                }
            }
        }
    }

    fun resetExportUri() {
        _exportUri.value = null
    }

    fun updateFilterStats(selectedCollectionIds: Set<Long>, selectedTagIds: Set<Long>) {
        viewModelScope.launch(Dispatchers.IO) {
            val filteredBooks = getFilteredBooks(selectedCollectionIds, selectedTagIds)

            val totalSize = filteredBooks.sumOf { book ->
                book.files.sumOf { it.sizeBytes!!.toLong() }
            }

            _filteredBooksCount.postValue(filteredBooks.size)
            _filteredBooksSize.postValue(totalSize)
        }
    }

    private suspend fun getFilteredBooks(
        selectedCollectionIds: Set<Long>,
        selectedTagIds: Set<Long>
    ): List<BookFullInfo> {
        val allBooks = bookRepository.observeBooksFullInfo().first()
        return allBooks.filter { book ->
            val matchesCollection = if (selectedCollectionIds.isEmpty()) true
            else book.collections.any { it.collectionId in selectedCollectionIds }

            val matchesTags = if (selectedTagIds.isEmpty()) true
            else book.tags.any { it.tagId in selectedTagIds }

            matchesCollection && matchesTags
        }
    }
}