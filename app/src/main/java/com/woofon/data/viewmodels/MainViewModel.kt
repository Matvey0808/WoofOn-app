package com.woofon.data.viewmodels

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Pages {
    WOL,
    SSH,
    SETTINGS
}
class MainViewModel : ViewModel() {
    private val _isDarkTheme = MutableStateFlow(false)
    private val _idPage = MutableStateFlow(0)
    private val _selected = MutableStateFlow(Pages.WOL)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()
    val idPage: StateFlow<Int> = _idPage.asStateFlow()
    val selected: StateFlow<Pages> = _selected.asStateFlow()
    private val _selectedTheme = MutableStateFlow("System")
    val selectedTheme: StateFlow<String> = _selectedTheme.asStateFlow()

    fun switchingTheme(selectedTheme: String) {
        if (selectedTheme == "Light") {
            _isDarkTheme.value = false
            _selectedTheme.value = "Light"
        } else if (selectedTheme == "Dark") {
            _isDarkTheme.value = true
            _selectedTheme.value = "Dark"
        } else {
            _selectedTheme.value = "System"
        }
    }

    fun navigationPage(page: Int) {
        _idPage.value = page

        when(_idPage.value) {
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