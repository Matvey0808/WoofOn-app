package com.woofon.ui.pages.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class DialogSettings {
    THEME,
    LANGUAGE
}
class SettingsViewModel : ViewModel() {
    private val _isActiveThemeDialog = MutableStateFlow(false)
    val isActiveThemeDialog: StateFlow<Boolean> = _isActiveThemeDialog.asStateFlow()
    private val _isActiveLanguageDialog = MutableStateFlow(false)
    val isActiveLanguageDialog: StateFlow<Boolean> = _isActiveLanguageDialog.asStateFlow()

    fun toggleDialog(settingsTag: DialogSettings) {
        when (settingsTag) {
            DialogSettings.THEME -> {
                _isActiveThemeDialog.value = !_isActiveThemeDialog.value
            }

            DialogSettings.LANGUAGE -> {
                _isActiveLanguageDialog.value = !_isActiveLanguageDialog.value
            }
        }
    }
}