package com.example.readerapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.readerapp.data.model.Author
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookAuthor
import com.example.readerapp.data.model.BookCollection
import com.example.readerapp.data.model.Collection
import com.example.readerapp.data.model.BookFile
import com.example.readerapp.data.model.BookGenre
import com.example.readerapp.data.model.BookTag
import com.example.readerapp.data.model.Bookmark
import com.example.readerapp.data.model.Chapter
import com.example.readerapp.data.model.Converters
import com.example.readerapp.data.model.Genre
import com.example.readerapp.data.model.HighlightColor
import com.example.readerapp.data.model.Note
import com.example.readerapp.data.model.ReadingProgress
import com.example.readerapp.data.model.ReadingSession
import com.example.readerapp.data.model.Series
import com.example.readerapp.data.model.Tag

@TypeConverters(Converters::class)
@Database(
    entities = [
        Book::class,
        BookFile::class,
        Chapter::class,
        ReadingProgress::class,
        ReadingSession::class,
        Bookmark::class,
        Note::class,
        HighlightColor::class,
        Author::class,
        BookAuthor::class,
        Tag::class,
        BookTag::class,
        Collection::class,
        BookCollection::class,
        Series::class,
        Genre::class,
        BookGenre::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun bookFileDao(): BookFileDao
    abstract fun authorDao(): AuthorDao
    abstract fun bookAuthorDao(): BookAuthorDao
    abstract fun tagDao(): TagDao
    abstract fun bookTagDao(): BookTagDao
    abstract fun collectionDao(): CollectionDao
    abstract fun seriesDao(): SeriesDao
    abstract fun bookCollectionDao(): BookCollectionDao
    abstract fun genreDao(): GenreDao
    abstract fun bookGenreDao(): BookGenreDao
    abstract fun noteDao(): NoteDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun readingSessionDao(): ReadingSessionDao
    abstract fun readingProgressDao(): ReadingProgressDao
    abstract fun chapterDao(): ChapterDao
    abstract fun highlightColorDao(): HighlightColorDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "reader_app.db"
                )
                .fallbackToDestructiveMigration(true) // TODO Replace with migrations
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}