package com.woofon.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.woofon.data.viewmodels.models.DeviceModel
import com.woofon.data.viewmodels.HomeViewModel
import com.woofon.network.sendMagicPacket
import kotlinx.coroutines.launch

@Composable
fun DeviceCard(
    deviceModel: DeviceModel,
    sizeDeviceList: Int,
    addDeviceToList: (DeviceModel) -> Unit,
    listDevices: List<DeviceModel>
) {
    val scope = rememberCoroutineScope()
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .combinedClickable(
                indication = null,
                interactionSource = null,
                onClick = {
                    if (sizeDeviceList > 0) {
                        addDeviceToList(deviceModel)
                    } else {
                        scope.launch {
                            sendMagicPacket(
                                mac = deviceModel.macAddress,
                                broadcast = deviceModel.broadcastAddress,
                                port = deviceModel.port
                            )
                        }
                    }
                },
                onLongClick = {
                    addDeviceToList(deviceModel)
                }
            ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = if (listDevices.contains(deviceModel)) BorderStroke(
            2.dp,
            MaterialTheme.colorScheme.onPrimary
        ) else BorderStroke(2.dp, Color.Transparent),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(deviceModel.title, style = MaterialTheme.typography.titleMedium)
            Text(deviceModel.macAddress.chunked(2).joinToString(":"), style = MaterialTheme.typography.titleMedium)
        }
    }
}