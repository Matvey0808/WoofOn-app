package com.woofon.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.woofon.data.viewmodels.SSHViewModel
import com.woofon.data.viewmodels.TagTextFieldSSH

@Composable
fun SSHField(
    viewModel: SSHViewModel,
    label: String,
    state: String,
    tag: TagTextFieldSSH,
    error: Int
) {
    TextField(
        singleLine = true,
        colors = TextFieldDefaults.colors(
            cursorColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            focusedLabelColor = MaterialTheme.colorScheme.onSurface,
            disabledLabelColor = MaterialTheme.colorScheme.onSurface,
            focusedIndicatorColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.padding(horizontal = 26.dp, vertical = 6.dp),
        label = { Text(label, style = MaterialTheme.typography.titleSmall) },
        trailingIcon = {
            if (viewModel.isError.collectAsState().value[error]) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null
                )
            }
        },
        value = state,
        onValueChange = {
            viewModel.textInField(
                tag = tag,
                device = it,
                username = it,
                host = it,
                port = it,
                password = it
            )
        },
    )
}