package com.woofon.ui.pages.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel : ViewModel() {
    private val _isActiveDialog = MutableStateFlow(false)
    val isActiveDialog: StateFlow<Boolean> = _isActiveDialog.asStateFlow()

    fun toggleDialog() {
        _isActiveDialog.value = !_isActiveDialog.value
    }
}