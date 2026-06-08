package com.fretbook.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fretbook.data.settings.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val themeMode: String = "SYSTEM",
    val language: String = "ru",
    val seedColor: Int = 0
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsDataStore
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settings.themeMode, settings.language, settings.seedColor
    ) { theme, lang, color ->
        SettingsUiState(theme, lang, color)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setTheme(mode: String) = viewModelScope.launch { settings.setThemeMode(mode) }
    fun setLanguage(lang: String) {
        viewModelScope.launch { settings.setLanguage(lang) }
        val locales = androidx.core.os.LocaleListCompat.forLanguageTags(lang)
        androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(locales)
    }
    fun setSeedColor(color: Int) = viewModelScope.launch { settings.setSeedColor(color) }
}