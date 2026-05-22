package com.example.readerapp.data

import android.content.Context
import androidx.room.Room
import com.example.readerapp.data.database.AppDatabase
import com.example.readerapp.data.database.AuthorDao
import com.example.readerapp.data.database.BookAuthorDao
import com.example.readerapp.data.database.BookCollectionDao
import com.example.readerapp.data.database.BookDao
import com.example.readerapp.data.database.BookFileDao
import com.example.readerapp.data.database.BookTagDao
import com.example.readerapp.data.database.ChapterDao
import com.example.readerapp.data.database.CollectionDao
import com.example.readerapp.data.database.OpdsCatalogDao
import com.example.readerapp.data.database.ReadingProgressDao
import com.example.readerapp.data.database.ReadingSessionDao
import com.example.readerapp.data.database.TagDao
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.BookManager
import com.example.readerapp.domain.manager.FileSystemManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "reader.db").build()
    }

    @Provides
    @Singleton
    fun provideBookDao(db: AppDatabase): BookDao = db.bookDao()

    @Provides
    @Singleton
    fun provideBookFileDao(db: AppDatabase): BookFileDao = db.bookFileDao()

    @Provides
    @Singleton
    fun provideAuthorDao(db: AppDatabase): AuthorDao = db.authorDao()

    @Provides
    @Singleton
    fun provideBookAuthorDao(db: AppDatabase): BookAuthorDao = db.bookAuthorDao()

    @Provides
    @Singleton
    fun provideFileSystemManager(@ApplicationContext context: Context): FileSystemManager {
        return FileSystemManager(
            context = context,
            booksDirName = "books",
            imagesDirName = "images"
        )
    }

    @Provides
    @Singleton
    fun provideBookManager(fileSystemManager: FileSystemManager, @ApplicationContext context: Context): BookManager {
        return BookManager(fileSystemManager, context)
    }

    @Provides
    @Singleton
    fun provideReadingProgressDao(db: AppDatabase): ReadingProgressDao = db.readingProgressDao()

    @Provides
    @Singleton
    fun provideReadingSessionDao(db: AppDatabase): ReadingSessionDao = db.readingSessionDao()

    @Provides
    @Singleton
    fun provideOpdsCatalogDao(db:AppDatabase): OpdsCatalogDao = db.opdsCatalogDao()

    @Provides
    @Singleton
    fun provideBookCollectionDao(db:AppDatabase): BookCollectionDao = db.bookCollectionDao()

    @Provides
    @Singleton
    fun provideCollectionDao(db:AppDatabase): CollectionDao = db.collectionDao()

    @Provides
    @Singleton
    fun provideTagDao(db: AppDatabase): TagDao = db.tagDao()

    @Provides
    @Singleton
    fun provideBookTagDao(db: AppDatabase): BookTagDao = db.bookTagDao()

    @Provides
    @Singleton
    fun provideChapterDao(db: AppDatabase): ChapterDao = db.chapterDao()

}