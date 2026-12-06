package com.woofon.data.viewmodels

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.woofon.data.viewmodels.db.KeyDatabase
import com.woofon.data.viewmodels.models.KeyModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ManageKeysViewModel(application: Application) : AndroidViewModel(application) {
    private val _textTitleKey = MutableStateFlow("")
    private val _isActiveDialog = MutableStateFlow(false)
    private val _isError = MutableStateFlow(false)
    private val db = KeyDatabase.getInstance(application)
    private val dao = db.getKeyDao()
    var listFilesUri = MutableStateFlow<List<Uri?>>(emptyList())
    val listKeys: StateFlow<List<KeyModel>> = dao.getKeys()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    val textTitleKey: StateFlow<String> = _textTitleKey.asStateFlow()
    val isActiveDialog: StateFlow<Boolean> = _isActiveDialog.asStateFlow()
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    fun textInField(titleKey: String) {
        _textTitleKey.value = titleKey
        _isError.value = false
    }

    fun toggleDialog() {
        _isActiveDialog.value = !_isActiveDialog.value
        _textTitleKey.value = ""
    }

    fun addKey(key: String, title: String) {
        if (_textTitleKey.value.isEmpty()) {
            _isError.value = true
        } else {
            viewModelScope.launch {
                dao.addKey(KeyModel(title = title, content = key))
            }
            _isActiveDialog.value = false
            _textTitleKey.value = ""
            Log.d("ADD", "$title")
            Log.d("KEY", "${listFilesUri.value}")
        }
    }

    fun cancelKey() {
        listFilesUri.update { list ->
            list.dropLast(1)
        }
        Log.d("CANCEL", "${listFilesUri.value}")
    }
}
