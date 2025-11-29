package com.example.readerapp.data

import android.content.Context
import androidx.room.Room
import com.example.readerapp.data.database.AppDatabase
import com.example.readerapp.data.repository.BookRepository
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
    fun provideBookRepository(db: AppDatabase): BookRepository {
        return BookRepository(
            bookDao = db.bookDao(),
            bookFile = db.bookFileDao()
        )
    }
}