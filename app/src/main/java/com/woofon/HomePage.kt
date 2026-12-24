package com.woofon

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.woofon.components.DeviceDialog
import com.woofon.components.EmptyListPlaceholder
import com.woofon.data.viewmodels.HomeViewModel
import com.woofon.components.DeviceCard
import com.woofon.data.viewmodels.models.DeviceModel
import com.woofon.theme.WoofOnTheme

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

    HomeContent(
        devices = devices,
        itemContent = { items ->
            DeviceCard(
                deviceModel = items,
                sizeDeviceList = listSelectedDevice.size,
                addDeviceToList = { viewModel.addDeviceToList(items) },
                listDevices = listSelectedDevice,
                isSending = items.id in sendingDeviceIds,
                onWakeClick = { viewModel.wakeDevice(items) }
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
                text = "Нет добавленных устройств.\nДобавьте первое устройство кнопкой «+»",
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
                    port = 9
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
            }
        )
    }
}