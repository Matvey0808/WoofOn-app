package com.woofon.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.woofon.R
import com.woofon.ui.pages.home.TagsTextField
import com.woofon.data.models.DeviceModel

private data class WoLFieldData(
    val label: String,
    val tag: TagsTextField,
    val state: String,
    val error: Int,
    val keyboardOpt: KeyboardType,
    val visualTransformation: VisualTransformation,
    val errorText: String? = null
)

@Composable
fun DeviceDialog(
    isEdit: DeviceModel?,
    deviceName: String,
    macAddress: String,
    broadcastAddress: String,
    toggleDialog: () -> Unit,
    ports: List<String> = listOf("7", "9"),
    selectedPort: String,
    portSwitching: (String) -> Unit,
    saveDeviceCard: () -> Unit,
    isError: List<Boolean>,
    isMacFormatError: Boolean,
    textInField: (String, TagsTextField) -> Unit

) {
    val isEditing = isEdit != null
    val fields = listOf(
        WoLFieldData(
            label = stringResource(R.string.device_name),
            tag = TagsTextField.DEVICE,
            state = deviceName,
            error = 0,
            keyboardOpt = KeyboardType.Unspecified,
            visualTransformation = VisualTransformation.None
        ),
        WoLFieldData(
            label = "MAC Address",
            tag = TagsTextField.MAC,
            state = macAddress,
            error = 1,
            keyboardOpt = KeyboardType.Unspecified,
            visualTransformation = MacVisualTransformation(),
            errorText = if (isMacFormatError) "Incorrect format mac" else null
        ),
        WoLFieldData(
            label = "Broadcast Address",
            tag = TagsTextField.BROADCAST,
            state = broadcastAddress,
            error = 2,
            keyboardOpt = KeyboardType.Unspecified,
            visualTransformation = VisualTransformation.None,
        )
    )
    Dialog(onDismissRequest = { toggleDialog() }) {
        Card(
            modifier = Modifier.width(300.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (isEditing) stringResource(R.string.edit_device) else stringResource(R.string.add_device),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
                fields.forEach { field ->
                    WoLField(
                        label = field.label,
                        tag = field.tag,
                        state = field.state,
                        error = field.error,
                        keyboardOpt = field.keyboardOpt,
                        visualTransformation = field.visualTransformation,
                        isError = isError,
                        errorText = field.errorText,
                        textInField = textInField
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.port), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.padding(vertical = 10.dp))
                    ports.forEach { text ->
                        RadioButton(
                            selected = (text == selectedPort),
                            onClick = { portSwitching(text) }
                        )
                        Text(text, style = MaterialTheme.typography.titleSmall)
                    }
                }
                Button(
                    onClick = { saveDeviceCard() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        if (isEditing) stringResource(R.string.save) else stringResource(R.string.add),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}
