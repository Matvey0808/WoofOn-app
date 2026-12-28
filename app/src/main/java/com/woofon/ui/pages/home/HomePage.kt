package com.woofon.ui.pages.home

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.woofon.PreviewScreen
import com.woofon.R
import com.woofon.ui.components.DeviceDialog
import com.woofon.ui.components.EmptyListPlaceholder
import com.woofon.ui.components.DeviceCard
import com.woofon.data.models.DeviceModel
import com.woofon.theme.WoofOnTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@Composable
fun HomePage(
    viewModel: HomeViewModel,
) {
    val devices by viewModel.devices.collectAsState()
    val listSelectedDevice by viewModel.listDevices.collectAsState()
    val sendingDeviceIds by viewModel.sendingDeviceIds.collectAsState()
    val isActiveDialog by viewModel.isActiveDialog.collectAsState()
    val selectedPort by viewModel.selectedPort.collectAsState()
    val deviceName by viewModel.textDeviceName.collectAsState()
    val macName by viewModel.textMacAddress.collectAsState()
    val broadcastName by viewModel.textBroadcastAddress.collectAsState()
    val errorWOL = viewModel.errorWOL
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var currentErrorToast by remember { mutableStateOf<Toast?>(null) }
    val error_toast = stringResource(R.string.error_toast)

    HomeContent(
        devices = devices,
        itemContent = { items ->
            DeviceCard(
                deviceModel = items,
                sizeDeviceList = listSelectedDevice.size,
                addDeviceToList = { viewModel.addDeviceToList(items) },
                listDevices = listSelectedDevice,
                isSending = items.id in sendingDeviceIds,
                onWakeClick = { scope.launch { viewModel.wakeDevice(items) } },
            )
        },
    )

    when {
        isActiveDialog -> {
            DeviceDialog(
                isEdit = viewModel.editingDevice.collectAsState().value,
                deviceName = deviceName,
                macAddress = macName,
                broadcastAddress = broadcastName,
                toggleDialog = viewModel::toggleDialog,
                selectedPort = selectedPort,
                portSwitching = viewModel::portSwitching,
                saveDeviceCard = viewModel::saveDeviceCard,
                isError = viewModel.isError.collectAsState().value,
                isMacFormatError = viewModel.isMacFormatError.collectAsState().value,
                textInField = viewModel::textInField
            )
        }
    }

    LaunchedEffect(Unit) {
        errorWOL.collect { error ->
            if (error.isNotEmpty()) {
                currentErrorToast?.cancel()
                currentErrorToast = Toast.makeText(
                    context,
                    error_toast,
                    Toast.LENGTH_LONG
                ).apply { show() }
            }
        }
    }
}

@Composable
fun HomeContent(
    devices: List<DeviceModel>,
    itemContent: @Composable (DeviceModel) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            items(devices) { items ->
                itemContent(items)
            }
        }
        if (devices.isEmpty()) {
            EmptyListPlaceholder(
                text = stringResource(R.string.empty_device_list),
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@PreviewScreen
@Composable
private fun HomePagePreview() {
    WoofOnTheme {
        HomeContent(
            devices = listOf(
                DeviceModel(
                    id = 0,
                    title = "My PC",
                    macAddress = "33:33:33:44:44:44",
                    broadcastAddress = "198.168.0.3",
                    port = 9,
                ),
                DeviceModel(
                    id = 0,
                    title = "My Laptop",
                    macAddress = "11:11:11:55:55:55",
                    broadcastAddress = "127.0.0.1",
                    port = 9
                )
            ),
            itemContent = { items ->
                DeviceCard(
                    deviceModel = items,
                    sizeDeviceList = 0,
                    addDeviceToList = {},
                    listDevices = listOf()
                )
            },
        )
    }
}