package com.example.readerapp.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookFile
import com.example.readerapp.data.model.BookFullInfo
import com.example.readerapp.data.model.Collection
import com.example.readerapp.data.model.Tag
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.data.repository.CollectionRepository
import com.example.readerapp.data.repository.TagRepository
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.any
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val fileSystemManager: FileSystemManager,
    private val collectionRepository: CollectionRepository,
    private val tagRepository: TagRepository
) : ViewModel() {
    private var bookId: Long = 0L

    suspend fun getBook(bookId: Long): BookFullInfo {
        val book = bookRepository.getBookFullInfo(bookId)

        return book
    }

    val collections: Flow<List<Collection>> =
        collectionRepository.observeCollections()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun updateBookCollection(bookId: Long, collectionId: Long) {
        viewModelScope.launch {
            collectionRepository.setBookCollection(bookId, collectionId)
        }
    }

    suspend fun getCollectionIdByBookId(bookId: Long): Long {
        val collectionPair = collectionRepository.observeCollectionsOfBook(bookId).first().firstOrNull()
        return collectionPair?.collectionId ?: -1
    }

    fun removeBookFromCollection(bookId: Long) {
        viewModelScope.launch {
            collectionRepository.removeBookFromCollection(bookId)
        }
    }

    fun getCoverFullPath(coverPath: String): String {
        val coverFullPath = fileSystemManager.getFullImagePath(coverPath)
        return coverFullPath
    }

    val allTags: Flow<List<Tag>> = tagRepository.observeAllTags()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addTagToBook(bookId: Long, tagId: Long) {
        viewModelScope.launch {
            tagRepository.addTagToBook(bookId, tagId)
        }
    }

    fun removeTagFromBook(bookId: Long, tagId: Long) {
        viewModelScope.launch {
            tagRepository.removeTagFromBook(bookId, tagId)
        }
    }

    suspend fun createTag(name: String, description: String?): Long {
        val tag = Tag(
            name = name,
            description = description
        )
        return tagRepository.addTag(tag)
    }

    fun observeBookTags(bookId: Long): Flow<List<Tag>> {
        return tagRepository.observeTagsOfBook(bookId)
    }

    suspend fun getBookFile(bookId: Long): File {
        val bookFiles = bookRepository.observeFiles(bookId).first()

        val bookFile = bookFiles.first()

        return fileSystemManager.getBookFile(bookFile.filePath)

    }
}