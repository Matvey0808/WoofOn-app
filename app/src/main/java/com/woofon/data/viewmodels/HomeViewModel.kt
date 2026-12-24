package com.woofon.data.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.woofon.data.viewmodels.db.DeviceDatabase
import com.woofon.data.viewmodels.models.DeviceModel
import com.woofon.network.sendMagicPacket
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TagsTextField {
    DEVICE,
    MAC,
    BROADCAST
}

/** Минимальная длительность пульсации карточки при отправке Wake-on-LAN, мс */
private const val MIN_PULSE_DURATION_MS = 1500L

/** Сколько ещё мс пульсация продолжает работать после выполнения команды (плавное завершение) */
private const val PULSE_TAIL_DURATION_MS = 700L

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val _textDeviceName = MutableStateFlow("")
    private val _textMacAddress = MutableStateFlow("")
    private val _textBroadcastAddress = MutableStateFlow("")
    private val _ports = MutableStateFlow(listOf("7", "9"))
    private val _selectedPort = MutableStateFlow(_ports.value[1])
    private val _isActiveDialog = MutableStateFlow(false)
    private val _editingDevice = MutableStateFlow<DeviceModel?>(null)
    private val db = DeviceDatabase.getInstance(application)
    private val dao = db.getDeviceDao()
    val devices: StateFlow<List<DeviceModel>> = dao.getDevices()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    private val _isSelect = MutableStateFlow(false)
    private val _isError = MutableStateFlow(mutableStateListOf(false, false, false))
    private val _isMacFormatError = MutableStateFlow(false)
    private val _listDevices = MutableStateFlow<List<DeviceModel>>(emptyList())
    val textDeviceName: StateFlow<String> = _textDeviceName.asStateFlow()
    val textMacAddress: StateFlow<String> = _textMacAddress.asStateFlow()
    val textBroadcastAddress: StateFlow<String> = _textBroadcastAddress.asStateFlow()
    val ports: StateFlow<List<String>> = _ports.asStateFlow()
    val selectedPort: StateFlow<String> = _selectedPort.asStateFlow()
    val isActiveDialog: StateFlow<Boolean> = _isActiveDialog.asStateFlow()
    val editingDevice: StateFlow<DeviceModel?> = _editingDevice.asStateFlow()
    val isError: StateFlow<List<Boolean>> = _isError.asStateFlow()
    val isMacFormatError: StateFlow<Boolean> = _isMacFormatError.asStateFlow()
    val isSelect: StateFlow<Boolean> = _isSelect.asStateFlow()
    val listDevices: StateFlow<List<DeviceModel>> = _listDevices.asStateFlow()
    /** Количество активных отправок для каждого устройства */
    private val sendingCounts = mutableMapOf<Int, Int>()

    /** id устройств, для которых сейчас отправляется Wake-on-LAN пакет (их карточки пульсируют) */
    private val _sendingDeviceIds = MutableStateFlow<Set<Int>>(emptySet())
    val sendingDeviceIds: StateFlow<Set<Int>> = _sendingDeviceIds.asStateFlow()

    /**
     * Отправляет Wake-on-LAN пакет устройству.
     * Пока команда не выполнена, id устройства находится в [sendingDeviceIds] —
     * карточка в это время пульсирует цветом. Несколько устройств могут
     * отправляться одновременно.
     */
    fun wakeDevice(device: DeviceModel) {
        val id = device.id
        sendingCounts[id] = (sendingCounts[id] ?: 0) + 1
        _sendingDeviceIds.value = _sendingDeviceIds.value + id
        viewModelScope.launch {
            try {
                coroutineScope {
                    // Сама отправка пакета
                    launch {
                        sendMagicPacket(
                            mac = device.macAddress,
                            broadcast = device.broadcastAddress,
                            port = device.port
                        )
                    }
                    // Минимальное время показа анимации, чтобы она была заметна
                    // (UDP-отправка завершается почти мгновенно)
                    launch { delay(MIN_PULSE_DURATION_MS) }
                }
                // Даём анимации ещё немного поработать после выполнения команды,
                // чтобы она успела плавно завершиться, а не оборвалась резко
                delay(PULSE_TAIL_DURATION_MS)
            } finally {
                val remaining = (sendingCounts[id] ?: 1) - 1
                if (remaining <= 0) {
                    sendingCounts.remove(id)
                    _sendingDeviceIds.value = _sendingDeviceIds.value - id
                } else {
                    sendingCounts[id] = remaining
                }
            }
        }
    }

    fun textInField(
        value: String,
        tag: TagsTextField
    ) {
        when (tag) {
            TagsTextField.DEVICE -> {
                if (value.length < _textDeviceName.value.length || value.length <= 24) {
                    _textDeviceName.value = value
                    _isError.value[0] = false
                }
            }

            TagsTextField.MAC -> {
                if (value.length < _textMacAddress.value.length || value.length <= 12) {
                    _textMacAddress.value = value.replace(Regex("[^a-fA-F0-9]"), "")
                    _isError.value[1] = false
                    _isMacFormatError.value = false
                }
            }

            TagsTextField.BROADCAST -> {
                _textBroadcastAddress.value = value
                _isError.value[2] = false
            }
        }
    }

    fun portSwitching(port: String) {
        _selectedPort.value = port
    }

    fun toggleDialog() {
        _isActiveDialog.value = !_isActiveDialog.value
        _isSelect.value = false
        _editingDevice.value = null
        cleanField()
        _listDevices.value = emptyList()
        _selectedPort.value = _ports.value[1]
    }
    fun editDeviceCard(deviceModel: DeviceModel) {
        _editingDevice.value = deviceModel
        _textDeviceName.value = deviceModel.title
        _textMacAddress.value = deviceModel.macAddress
        _textBroadcastAddress.value = deviceModel.broadcastAddress
        _selectedPort.value = deviceModel.port.toString()
        _isMacFormatError.value = false
        _isActiveDialog.value = true
    }

    fun saveDeviceCard() {
        val textStateList =
            listOf(_textDeviceName.value, _textMacAddress.value, _textBroadcastAddress.value)

        for ((i, j) in _isError.value.indices.zip(textStateList)) {
            if (j.trim().isEmpty()) {
                _isError.value[i] = true
            } else {
                _isError.value[i] = false
            }
        }

        if (_textMacAddress.value.isNotEmpty()) {
            _isMacFormatError.value = !isValidMacAddress(_textMacAddress.value)
        }

        if (_isError.value.all { !it } && !_isMacFormatError.value) {
            val editingDevice = _editingDevice.value
            val deviceModel = DeviceModel(
                id = editingDevice?.id ?: 0,
                title = _textDeviceName.value.trim(),
                macAddress = _textMacAddress.value.trim(),
                broadcastAddress = _textBroadcastAddress.value.trim(),
                port = _selectedPort.value.toInt()
            )
            viewModelScope.launch {
                if (editingDevice == null) {
                    dao.addDevice(device = deviceModel)
                } else {
                    dao.updateDevice(device = deviceModel)
                    _listDevices.value = emptyList()
                    _isSelect.value = false
                }
            }
            _isActiveDialog.value = false
            _editingDevice.value = null
            cleanField()
            _selectedPort.value = _ports.value[1]
        }
    }

    fun isSelectDeviceCard(isBack: Boolean = false) {
        if (isBack) {
            _listDevices.value = emptyList()
        }
        if (_listDevices.value.isNotEmpty()) {
            _isSelect.value = true
        } else {
            _isSelect.value = false
        }
    }

    fun deleteDeviceCard(id: List<Int>) {
        viewModelScope.launch {
            dao.deleteDevice(idDevice = id)
            _listDevices.value = emptyList()
            _isSelect.value = false
        }
    }

    fun addDeviceToList(device: DeviceModel) {
        if (!_listDevices.value.contains(device)) {
            _listDevices.value += device
        } else {
            _listDevices.value -= device
        }
        isSelectDeviceCard()
        Log.d("LIST", "${_listDevices.value}, ${_listDevices.value.size}")
    }

    fun cleanField() {
        _textDeviceName.value = ""
        _textMacAddress.value = ""
        _textBroadcastAddress.value = ""
        _isError.value.fill(false)
        _isMacFormatError.value = false
    }

    private fun isValidMacAddress(mac: String): Boolean {
        val normalized = mac.replace(":", "").replace("-", "").trim()
        return normalized.length == 12 && normalized.all {
            it.isDigit() || it.lowercaseChar() in 'a'..'f'
        }
    }
}
