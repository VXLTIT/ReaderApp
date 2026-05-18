package com.example.readerapp.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.readerapp.domain.model.BookSort
import com.example.readerapp.domain.model.LibraryViewMode
import com.example.readerapp.domain.model.ReaderSettings
import com.example.readerapp.domain.model.TextAlignment
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(
    name = "reader_settings"
)


@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val FONT_SIZE = floatPreferencesKey("font_size")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val IS_PAGED = booleanPreferencesKey("is_paged")
        val HORIZONTAL_PADDING = intPreferencesKey("horizontal_padding")
        val ALIGNMENT = stringPreferencesKey("alignment")

        val APP_THEME = stringPreferencesKey("app_theme")

        val MAIN_PAGE_COLLECTION_ID = longPreferencesKey("main_page_collection_id")

        val LIBRARY_VIEW_MODE = stringPreferencesKey("library_view_mode")
        val LIBRARY_SORT_MODE = stringPreferencesKey("library_sort_mode")


    }

    val readerSettings: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
        ReaderSettings(
            fontSize = prefs[Keys.FONT_SIZE] ?: 18f,
            fontFamily = prefs[Keys.FONT_FAMILY] ?: "serif",
            isPaged = prefs[Keys.IS_PAGED] ?: false,
            horizontalPadding = prefs[Keys.HORIZONTAL_PADDING] ?: 20,
            alignment = TextAlignment.valueOf(prefs[Keys.ALIGNMENT] ?: TextAlignment.LEFT.name)
        )
    }

    suspend fun updateSettings(update: (ReaderSettings) -> ReaderSettings) {
        context.dataStore.edit { prefs ->
            val current = ReaderSettings(
                fontSize = prefs[Keys.FONT_SIZE] ?: 18f,
                fontFamily = prefs[Keys.FONT_FAMILY] ?: "serif",
                isPaged = prefs[Keys.IS_PAGED] ?: false,
                horizontalPadding = prefs[Keys.HORIZONTAL_PADDING] ?: 20,
                alignment = TextAlignment.valueOf(prefs[Keys.ALIGNMENT] ?: TextAlignment.LEFT.name)
            )
            val new = update(current)
            prefs[Keys.FONT_SIZE] = new.fontSize
            prefs[Keys.FONT_FAMILY] = new.fontFamily
            prefs[Keys.IS_PAGED] = new.isPaged
            prefs[Keys.HORIZONTAL_PADDING] = new.horizontalPadding
            prefs[Keys.ALIGNMENT] = new.alignment.name
        }
    }

    val appTheme: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_THEME] ?: "system"
    }

    suspend fun setAppTheme(theme: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_THEME] = theme
        }
    }

    val mainPageCollectionId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[Keys.MAIN_PAGE_COLLECTION_ID]
    }

    suspend fun setMainPageCollectionId(collectionId: Long?) {
        context.dataStore.edit { prefs ->
            if (collectionId == null) prefs.remove(Keys.MAIN_PAGE_COLLECTION_ID)
            else prefs[Keys.MAIN_PAGE_COLLECTION_ID] = collectionId
        }
    }

    val libraryViewMode: Flow<LibraryViewMode> = context.dataStore.data.map { prefs ->
        val modeName = prefs[Keys.LIBRARY_VIEW_MODE] ?: LibraryViewMode.LIST.name
        LibraryViewMode.valueOf(modeName)
    }

    val librarySortMode: Flow<BookSort> = context.dataStore.data.map { prefs ->
        val sortName = prefs[Keys.LIBRARY_SORT_MODE] ?: BookSort.DATE_DESC.name
        BookSort.valueOf(sortName)
    }

    suspend fun setLibraryViewMode(mode: LibraryViewMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LIBRARY_VIEW_MODE] = mode.name
        }
    }

    suspend fun setLibrarySortMode(sort: BookSort) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LIBRARY_SORT_MODE] = sort.name
        }
    }
}