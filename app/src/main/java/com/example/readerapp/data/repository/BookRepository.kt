package com.example.readerapp.data.repository

import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.example.readerapp.data.database.AuthorDao
import com.example.readerapp.data.database.BookAuthorDao
import com.example.readerapp.data.database.BookDao
import com.example.readerapp.data.database.BookFileDao
import com.example.readerapp.data.database.ChapterDao
import com.example.readerapp.data.database.ReadingSessionDao
import com.example.readerapp.data.model.BookWithAuthors

import com.example.readerapp.data.model.Author
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookAuthor
import com.example.readerapp.data.model.BookFile
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.model.BookFullInfo
import com.example.readerapp.data.model.BookWithSize
import com.example.readerapp.data.model.Chapter
import com.example.readerapp.data.model.FullBookWithSession
import com.example.readerapp.data.model.ReadingSession
import com.example.readerapp.domain.manager.BookManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val bookFileDao: BookFileDao,
    private val bookManager: BookManager,
    private val authorDao: AuthorDao,
    private val bookAuthorDao: BookAuthorDao,
    private val readingSessionDao: ReadingSessionDao,
    private val chapterDao: ChapterDao,
) {
    // book

    fun observeAllBooks() = bookDao.observeAll()
    fun observeBook(bookId: Long) = bookDao.observeFullById(bookId)

    suspend fun getBookById(bookId: Long) = bookDao.getById(bookId)
    suspend fun insertBook(book: Book): Long = bookDao.insert(book)
    suspend fun updateBook(book: Book) = bookDao.update(book)
    suspend fun deleteBook(book: Book) = bookDao.delete(book)

    suspend fun searchBooksByName(bookName: String) = bookDao.search(bookName)

    // bookFile


    fun observeFiles(bookId: Long): Flow<List<BookFile>> =
        bookFileDao.observeByBook(bookId)

    suspend fun insertBookFile(file: BookFile): Long =
        bookFileDao.insert(file)


    suspend fun deleteFileById(fileId: Long) =
        bookFileDao.deleteByFileId(fileId)

    suspend fun deleteFilesByBook(bookId: Long) =
        bookFileDao.deleteForBook(bookId)

    fun observeAllBooksWithSize(): Flow<List<BookWithSize>> =
        bookDao.observeAllBooksWithSize()

    suspend fun importBook(uri: Uri): Long? {
        val parsed = bookManager.importBookFromUri(uri)
        if (parsed == null || parsed.fileHash == null) {
            Log.d("BookRepository", "Не удалось распарсить файл или получить хэш")
            return null
        }

        if (bookFileDao.existsByHash(parsed.fileHash)) {
            Log.d("BookRepository", "Файл уже существует")
            bookManager.deleteBookFileByPath(parsed.fileName)
            parsed.coverImage?.let { bookManager.deleteCoverByPath(it) }
            return null
        }

        val bookId = insertBook(Book(
            title = parsed.title,
            subtitle = null,
            coverPath = parsed.coverImage,
            description = parsed.description,
            seriesId = null
        ))
        try {
            insertBookFile(BookFile(
                bookId = bookId,
                filePath = parsed.fileName,
                coverPath = null,
                format = parsed.format!!.name,
                isPrimary = false,
                fileHash = parsed.fileHash,
                sizeBytes = parsed.fileSize,
                addedAt = System.currentTimeMillis()
            ))

            if (parsed.authors!!.isNotEmpty()) {
                for(author in parsed.authors) {
                    var authorId = getAuthorByFullName(author)?.authorId
                    if (authorId == null) {
                        authorId = addAuthor(Author(
                            fullName = author,
                            firstName = null,
                            lastName = null,
                            patronymic = null
                        ))
                    }
                    linkAuthorToBook(bookId, authorId)
                }
            }

            if (parsed.chapters.isNotEmpty()) {
                val dbChapters = parsed.chapters.map { pc ->
                    Chapter(
                        bookId = bookId,
                        chapterIndex = pc.index,
                        title = pc.title,
                        filePath = pc.href
                    )
                }
                insertChapters(dbChapters)
            }

            return bookId
        } catch (e: Exception) {
            Log.e("BookRepository", "Ошибка сохранения данных(файла или авторов)")
            deleteBook(getBookById(bookId)!!)
            return null
        }
    }

    suspend fun importFromFolder(folderUri: Uri) {
        val root = DocumentFile.fromTreeUri(bookManager.getContext(), folderUri) ?: return
        scanDirectory(root)
    }

    private suspend fun scanDirectory(directory: DocumentFile) {
        directory.listFiles().forEach { file ->
            if (file.isDirectory) {
                scanDirectory(file)
            } else {
                val extension = file.name?.substringAfterLast(".", "")?.lowercase()
                if (BookFormat.supportedExtensions.contains(extension) && extension != "zip") {
                    importBook(file.uri)
                }
            }
        }
    }

    suspend fun importZip(uri: Uri) {
        val extractedUris = bookManager.getFileSystemManager().extractBooksFromZip(uri)

        extractedUris.forEach { tempUri ->
            importBook(tempUri)
            tempUri.path?.let { File(it).delete() }
        }
    }

    suspend fun deleteBookFull(bookId: Long) {
        val book = getBookById(bookId) ?: return
        unlinkAuthor(bookId)

        val files = bookFileDao.getFilesByBookId(bookId)
        files.forEach { file ->
            bookManager.deleteBookFileByPath(file.filePath)
            file.coverPath?.let { bookManager.deleteCoverByPath(it) }
        }

        deleteFilesByBook(bookId)
        book.coverPath?.let { bookManager.deleteCoverByPath(it) }

        deleteBook(book)

        deleteBook(getBookById(bookId)!!)

    }

    // authors
    fun observeAuthorsOfBook(bookId: Long) =
        authorDao.observeByBook(bookId)

    suspend fun addAuthor(author: Author): Long =
        authorDao.insert(author)

    suspend fun getAuthorByFullName(fullName: String): Author? =
        authorDao.findByName(fullName)

    suspend fun linkAuthorToBook(bookId: Long, authorId: Long) =
        bookAuthorDao.insert(BookAuthor(bookId, authorId))

    suspend fun unlinkAuthor(bookId: Long) =
        bookAuthorDao.deleteForBook(bookId)

    fun getRecentBooks(): Flow<List<Book>> {
        return bookDao.getRecentBooks()
    }


    fun observeAllBooksWithAuthors(): Flow<List<BookWithAuthors>> =
        bookDao.observeAllBooksWithAuthors()

    fun searchBooksWithAuthors(query: String): Flow<List<BookWithAuthors>> =
        bookDao.searchBooksWithAuthors(query)

    fun observeBooksFullInfo(): Flow<List<BookFullInfo>> {
        return bookDao.observeAllFullBooks()
    }

    suspend fun getBookFullInfo(id: Long): BookFullInfo {
        return bookDao.getFullBookById(id)
    }

    fun observeBooksFullInfoWithLastSession(): Flow<List<FullBookWithSession>> {
        return bookDao.observeAllFullBooks()
            .flatMapLatest { books ->
                if (books.isEmpty()) {
                    return@flatMapLatest flowOf(emptyList())
                }
                val flows = books.map { book ->
                    readingSessionDao.getLastSession(book.book.bookId)
                        .map { session ->
                            FullBookWithSession(book, session)
                        }
                }

                combine(flows) { it.toList() }

            }
    }


    fun observeBooksByCollection(collectionId: Long): Flow<List<Book>> {
        return bookDao.getBooksByCollection(collectionId)
    }


    fun observeChapters(bookId: Long): Flow<List<Chapter>> =
        chapterDao.observeByBook(bookId)

    suspend fun insertChapters(chapters: List<Chapter>) =
        chapterDao.insertAll(chapters)

    suspend fun deleteByBook(bookId: Long) =
        chapterDao.deleteForBook(bookId)

    // bookmarks

//    fun observeBookmarks(bookId: Long) =
//        bookmarkDao.observeByBook(bookId)
//    suspend fun addBookmark(bookmark: Bookmark) =
//        bookmarkDao.insert(bookmark)
//    suspend fun deleteBookmark(bookmark: Bookmark) =
//        bookmarkDao.delete(bookmark)
//

//    // chapter
//
//    fun observeChapters(bookId: Long): Flow<List<Chapter>> =
//        chapterDao.observeByBook(bookId)
//
//    suspend fun insertChapters(chapters: List<Chapter>) =
//        chapterDao.insertAll(chapters)
//
//    suspend fun deleteChapterByBook(bookId: Long) =
//        chapterDao.deleteForBook(bookId)
//
//    // collection
//
//    fun observeCollections() = collectionDao.observeAll()
//
//    fun observeCollectionsOfBook(bookId: Long) =
//        collectionDao.observeCollectionsOfBook(bookId)
//
//    suspend fun addCollection(c: Collection): Long =
//        collectionDao.insert(c)
//
//    suspend fun addBookToCollection(bookId: Long, collectionId: Long, sortOrder: Int?) =
//        bookCollectionDao.insert(BookCollection(bookId, collectionId, sortOrder))
//
//    suspend fun removeBookFromCollection(bookId: Long) =
//        bookCollectionDao.deleteForBook(bookId)
//
//    // genre
//    fun observeGenres() = genreDao.observeAll()
//    suspend fun attachGenre(bookId: Long, genreId: Long) =
//        bookGenreDao.insert(BookGenre(bookId, genreId))
//
//
//    // highlightColor
//    fun observeHighlightColors() =
//        highlightColorDao.observeAll()
//
//    suspend fun getHighlightColor(id: Long) =
//        highlightColorDao.getColorById(id)
//
//    suspend fun addHighlightColor(color: HighlightColor): Long =
//        highlightColorDao.insert(color)
//
//    // Note
//    fun observeNotesOfBook(bookId: Long) =
//        noteDao.observeByBook(bookId)
//
//    suspend fun addNote(note: Note): Long =
//        noteDao.insert(note)
//
//    suspend fun deleteNote(note: Note) =
//        noteDao.delete(note)
//
//    // ReadingProgress
//    fun observeProgress(bookId: Long): Flow<ReadingProgress?> =
//        readingProgressDao.observeProgressForBook(bookId)
//
//    suspend fun setProgress(progress: ReadingProgress) =
//        readingProgressDao.insert(progress)
//
//    suspend fun deleteProgressByBook(bookId: Long) =
//        readingProgressDao.deleteProgressForBook(bookId)
//
//    // ReadingSession
//    fun observeSessions(bookId: Long): Flow<List<ReadingSession>> =
//        readingSessionDao.observeByBook(bookId)
//
//    suspend fun addSession(session: ReadingSession) =
//        readingSessionDao.insert(session)
//
//    suspend fun deleteSessionByBook(bookId: Long) =
//        readingSessionDao.deleteByBookId(bookId)
//
//
//    // Series
//    fun observeSeries() = seriesDao.observeAll()
//    suspend fun addSeries(s: Series) = seriesDao.insert(s)
//    suspend fun updateSeries(s: Series) = seriesDao.update(s)
//    suspend fun deleteSeries(s: Series) = seriesDao.delete(s)
//
//    // Tag
//    fun observeTagsOfBook(bookId: Long) =
//        tagDao.observeTagsOfBook(bookId)
//
//    suspend fun addTag(tag: Tag): Long =
//        tagDao.insert(tag)
//
//    suspend fun addTagToBook(bookId: Long, tagId: Long) =
//        bookTagDao.insert(BookTag(bookId, tagId))
//
//    suspend fun removeTagFromBook(bookId: Long) =
//        bookTagDao.deleteForBook(bookId)
}