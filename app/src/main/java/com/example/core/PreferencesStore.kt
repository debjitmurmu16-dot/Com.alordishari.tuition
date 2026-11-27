package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.alorDataStore by preferencesDataStore(name = "alor_dishari_prefs")

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "English"),
    BN("BN", "বাংলা")
}

data class AppPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val darkTheme: Boolean = false
)

class PreferencesStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")

    val preferencesFlow: Flow<AppPreferences> = context.alorDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val langCode = prefs[keyLanguage] ?: AppLanguage.EN.code
            val lang = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.EN
            val dark = prefs[keyDarkTheme] ?: false
            AppPreferences(language = lang, darkTheme = dark)
        }

    suspend fun setLanguage(language: AppLanguage) {
        runCatching { context.alorDataStore.edit { it[keyLanguage] = language.code } }
    }

    suspend fun setDarkTheme(darkTheme: Boolean) {
        runCatching { context.alorDataStore.edit { it[keyDarkTheme] = darkTheme } }
    }
}
