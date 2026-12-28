package com.woofon.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException

enum class Language(val label: String) {
    ENGLISH("English"),
    RUSSIAN("Russian"),
    SYSTEM("System")
}

private val Context.languageDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "language_preferences"
)

class LanguagePreferences(private val context: Context) {
    private val languageKey = stringPreferencesKey("language_key")

    val language: Flow<Language> = context.languageDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val storedMode = preferences[languageKey]
            Language.entries.firstOrNull { it.label == storedMode } ?: Language.SYSTEM
        }

    suspend fun setLanguage(language: Language) {
        context.languageDataStore.edit { preferences ->
            preferences[languageKey] = language.label
        }
    }
}