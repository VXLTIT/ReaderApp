package com.example.readerapp.data.repository

import android.content.Context
import android.net.Uri
import com.example.readerapp.data.database.AuthorDao
import com.example.readerapp.data.database.BookAuthorDao
import com.example.readerapp.data.database.BookCollectionDao
import com.example.readerapp.data.database.BookDao
import com.example.readerapp.data.database.BookFileDao
import com.example.readerapp.data.database.BookGenreDao
import com.example.readerapp.data.database.BookTagDao
import com.example.readerapp.data.database.BookmarkDao
import com.example.readerapp.data.database.ChapterDao
import com.example.readerapp.data.database.CollectionDao
import com.example.readerapp.data.database.GenreDao
import com.example.readerapp.data.database.HighlightColorDao
import com.example.readerapp.data.database.NoteDao
import com.example.readerapp.data.database.ReadingProgressDao
import com.example.readerapp.data.database.ReadingSessionDao
import com.example.readerapp.data.database.SeriesDao
import com.example.readerapp.data.database.TagDao
import com.example.readerapp.data.model.Author
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookAuthor
import com.example.readerapp.data.model.BookCollection
import com.example.readerapp.data.model.BookFile
import com.example.readerapp.data.model.BookGenre
import com.example.readerapp.data.model.BookTag
import com.example.readerapp.data.model.Bookmark
import com.example.readerapp.data.model.Chapter
import com.example.readerapp.data.model.Collection
import com.example.readerapp.data.model.HighlightColor
import com.example.readerapp.data.model.Note
import com.example.readerapp.data.model.ReadingProgress
import com.example.readerapp.data.model.ReadingSession
import com.example.readerapp.data.model.Series
import com.example.readerapp.data.model.Tag
import com.example.readerapp.domain.manager.BookManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
//    private val bookmarkDao: BookmarkDao,
    private val bookFile: BookFileDao, // TODO maybe replace with bookFileDao
    private val bookManager: BookManager,
    private val authorDao: AuthorDao,
    private val bookAuthorDao: BookAuthorDao,
//    private val chapterDao: ChapterDao,
//    private val collectionDao: CollectionDao,
//    private val bookCollectionDao: BookCollectionDao,
//    private val genreDao: GenreDao,
//    private val bookGenreDao: BookGenreDao,
//    private val noteDao: NoteDao,
//    private val highlightColorDao: HighlightColorDao,
//    private val tagDao: TagDao,
//    private val bookTagDao: BookTagDao,
//    private val seriesDao: SeriesDao,
//    private val readingSessionDao: ReadingSessionDao,
//    private val readingProgressDao: ReadingProgressDao,
) {
    // book

    fun observeAllBooks() = bookDao.observeAll()
    fun observeBook(bookId: Long) = bookDao.observeFullById(bookId)

    suspend fun getBookById(bookId: Long) = bookDao.getById(bookId)
    suspend fun insertBook(book: Book): Long = bookDao.insert(book)
    suspend fun updateBook(book: Book) = bookDao.update(book)
    suspend fun deleteBook(book: Book) = bookDao.delete(book)

    // bookFile


    fun observeFiles(bookId: Long): Flow<List<BookFile>> =
        bookFile.observeByBook(bookId)

    suspend fun insertBookFile(file: BookFile): Long =
        bookFile.insert(file)


    suspend fun deleteFileById(fileId: Long) =
        bookFile.deleteByFileId(fileId)

    suspend fun deleteFilesByBook(bookId: Long) =
        bookFile.deleteForBook(bookId)


    suspend fun importBook(uri: Uri): Long? {
        val parsed = bookManager.importBookFromUri(uri)
        if (parsed == null) {
            return null;
        }

        val bookId = insertBook(Book(
            title = parsed.title,
            subtitle = null,
            coverPath = parsed.coverImage,
            description = parsed.description,
            seriesId = null
        ))


        insertBookFile(BookFile(
            bookId = bookId,
            filePath = parsed.fileName,
            coverPath = null,
            format = parsed.format!!.name,
            isPrimary = false,
            fileHash = null,
            sizeBytes = parsed.fileSize,
            addedAt = System.currentTimeMillis()
        ))

        if (parsed.authors!!.isNotEmpty()) {
            for(author in parsed.authors) {
                val authorId = addAuthor(Author(
                    fullName = author,
                    firstName = null,
                    lastName = null,
                    patronymic = null
                ))
                linkAuthorToBook(bookId, authorId)
            }
        }

        return bookId
    }

    suspend fun deleteBookFull(bookId: Long) {

        unlinkAuthor(bookId)

        val files = bookFile.getFilesByBookId(bookId)
        files.forEach { file ->
            bookManager.deleteBookFileByPath(file.filePath)
        }

        deleteFilesByBook(bookId)

        // TODO delete cover

        deleteBook(getBookById(bookId)!!)

    }

    // authors
    fun observeAuthorsOfBook(bookId: Long) =
        authorDao.observeByBook(bookId)

    suspend fun addAuthor(author: Author): Long =
        authorDao.insert(author)

    suspend fun linkAuthorToBook(bookId: Long, authorId: Long) =
        bookAuthorDao.insert(BookAuthor(bookId, authorId))

    suspend fun unlinkAuthor(bookId: Long) =
        bookAuthorDao.deleteForBook(bookId)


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