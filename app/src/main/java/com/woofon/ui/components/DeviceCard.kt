package com.woofon.ui.components

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.woofon.data.models.DeviceModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@Composable
fun DeviceCard(
    deviceModel: DeviceModel,
    sizeDeviceList: Int,
    addDeviceToList: (DeviceModel) -> Unit,
    listDevices: List<DeviceModel>,
    isSending: Boolean = false,
    onWakeClick: (DeviceModel) -> Unit = {}
) {
    val pulseFraction = rememberCardPulse()
    val pulseBlend by animateFloatAsState(
        targetValue = if (isSending) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "deviceCardPulseBlend"
    )
    val surfaceColor = MaterialTheme.colorScheme.surface
    val contrastColor = if (surfaceColor.luminance() < 0.5f) Color.White else Color.Black
    val pulseColor = lerp(surfaceColor, contrastColor, 0.12f)
    val containerColor = lerp(surfaceColor, pulseColor, pulseFraction.value * pulseBlend)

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
                        onWakeClick(deviceModel)
                    }
                },
                onLongClick = {
                    addDeviceToList(deviceModel)
                }
            ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onBackground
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
            Text(
                deviceModel.macAddress.chunked(2).joinToString(":"),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun rememberCardPulse(): State<Float> {
    val transition = rememberInfiniteTransition(label = "deviceCardPulse")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "deviceCardPulseFraction"
    )
}
