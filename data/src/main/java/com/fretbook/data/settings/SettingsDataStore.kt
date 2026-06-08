package com.fretbook.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")      // LIGHT / DARK / SYSTEM
        val LANG = stringPreferencesKey("language")          // ru / en
        val SEED_COLOR = intPreferencesKey("seed_color")     // кастомный цвет (ARGB)
    }

    val themeMode: Flow<String> = context.dataStore.data.map {
        it[Keys.THEME] ?: "SYSTEM"
    }
    val language: Flow<String> = context.dataStore.data.map {
        it[Keys.LANG] ?: "ru"
    }
    val seedColor: Flow<Int> = context.dataStore.data.map {
        it[Keys.SEED_COLOR] ?: 0   // 0 = не задан, используем дефолт
    }

    suspend fun setThemeMode(value: String) {
        context.dataStore.edit { it[Keys.THEME] = value }
    }
    suspend fun setLanguage(value: String) {
        context.dataStore.edit { it[Keys.LANG] = value }
    }
    suspend fun setSeedColor(color: Int) {
        context.dataStore.edit { it[Keys.SEED_COLOR] = color }
    }
}