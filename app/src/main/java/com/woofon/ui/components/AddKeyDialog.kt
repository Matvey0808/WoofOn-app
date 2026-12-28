package com.woofon.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.woofon.R
import com.woofon.ui.pages.managekeys.ManageKeysViewModel

@Composable
fun AddKeyDialog(viewModel: ManageKeysViewModel, key: String) {
    Dialog(onDismissRequest = {
        viewModel.toggleDialog()
        viewModel.cancelKey()
    }) {
        Card(
            modifier = Modifier.width(300.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.background,
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.add_key),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(vertical = 14.dp)
                )
                Spacer(Modifier.padding(vertical = 6.dp))
                TextField(
                    colors = TextFieldDefaults.colors(
                        cursorColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.padding(horizontal = 26.dp, vertical = 6.dp),
                    label = { Text("key name", style = MaterialTheme.typography.titleSmall) },
                    trailingIcon = {
                        if (viewModel.isError.collectAsStateWithLifecycle().value) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null
                            )
                        }
                    },
                    value = viewModel.textTitleKey.collectAsState().value,
                    onValueChange = {
                        viewModel.textInField(it)
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Button(
                        onClick = {
                            viewModel.addKey(
                                title = viewModel.textTitleKey.value,
                                key = key
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(stringResource(R.string.add), style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}