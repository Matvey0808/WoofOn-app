package com.woofon

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.woofon.data.preferences.ThemeMode
import com.woofon.data.preferences.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Pages {
    WOL,
    SSH,
    SETTINGS
}

enum class Language(val label: String) {
    ENGLISH("English"),
    RUSSIAN("Russian"),
    SYSTEM("System")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val themePreferences = ThemePreferences(application)
    private val _idPage = MutableStateFlow(0)
    private val _selected = MutableStateFlow(Pages.WOL)
    val idPage: StateFlow<Int> = _idPage.asStateFlow()
    val selected: StateFlow<Pages> = _selected.asStateFlow()
    val selectedTheme: StateFlow<ThemeMode> = themePreferences.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ThemeMode.SYSTEM
    )
    private val _selectedLanguage = MutableStateFlow<Language>(Language.SYSTEM)
    val selectedLanguage: StateFlow<Language> = _selectedLanguage.asStateFlow()

    fun switchingTheme(theme: ThemeMode) {
        viewModelScope.launch {
            themePreferences.setThemeMode(theme)
        }
    }

    fun switchingLanguage(tag: String) {
        viewModelScope.launch {
            when (tag) {
                "en" -> { _selectedLanguage.value = Language.ENGLISH }
                "ru" -> { _selectedLanguage.value = Language.RUSSIAN }
                "" -> { _selectedLanguage.value = Language.SYSTEM }
            }
        }
    }

    fun navigationPage(page: Int) {
        _idPage.value = page

        when (_idPage.value) {
            0 -> {
                _selected.value = Pages.WOL
            }

            1 -> {
                _selected.value = Pages.SSH
            }

            2 -> {
                _selected.value = Pages.SETTINGS
            }
        }
        Log.d("SELECTED", "${_selected.value}")
    }
}
