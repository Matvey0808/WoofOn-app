package com.woofon.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.woofon.ui.pages.home.TagsTextField

@Composable
fun WoLField(
    label: String,
    state: String,
    error: Int,
    tag: TagsTextField,
    keyboardOpt: KeyboardType,
    visualTransformation: VisualTransformation,
    isError: List<Boolean>,
    errorText: String? = null,
    textInField: (String, TagsTextField) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 26.dp, vertical = 6.dp)
    ) {
        var showError by remember { mutableStateOf(false) }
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
            visualTransformation = visualTransformation,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label, style = MaterialTheme.typography.titleSmall) },
            trailingIcon = {
                if (isError[error] || errorText != null) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = errorText ?: "Error",
                            modifier = Modifier.clickable(
                                enabled = errorText != null
                            ) { showError = true }
                        )
                        DropdownMenu(
                            expanded = showError,
                            onDismissRequest = { showError = false }
                        ) {
                            Text(
                                text = errorText.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                )
                            )
                        }
                    }
                }
            },
            value = state,
            onValueChange = {
                textInField(it, tag)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardOpt
            )
        )
    }
}

class MacVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 12) text.text.substring(0..11) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i % 2 == 1 && i != 11) out += ":"
        }
        val macOffsetTranslator =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    if (offset <= 1) return offset
                    if (offset <= 3) return offset + 1
                    if (offset <= 5) return offset + 2
                    if (offset <= 7) return offset + 3
                    if (offset <= 9) return offset + 4
                    if (offset <= 11) return offset + 5
                    return 17
                }

                override fun transformedToOriginal(offset: Int): Int {
                    if (offset <= 2) return offset
                    if (offset <= 5) return offset - 1
                    if (offset <= 8) return offset - 2
                    if (offset <= 11) return offset - 3
                    if (offset <= 14) return offset - 4
                    if (offset <= 16) return offset - 5
                    return 12
                }
            }

        return TransformedText(AnnotatedString(out), macOffsetTranslator)
    }
}
