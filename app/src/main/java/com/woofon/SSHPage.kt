package com.woofon

import android.util.Log
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.woofon.components.PasswordDialog
import com.woofon.components.SSHCard
import com.woofon.components.SSHDialog
import com.woofon.data.viewmodels.ManageKeysViewModel
import com.woofon.data.viewmodels.SSHViewModel
import com.woofon.data.viewmodels.TagTextFieldSSH
import com.woofon.data.viewmodels.models.SSHModel
import com.woofon.theme.WoofOnTheme

@Composable
fun SSHPage(viewModel: SSHViewModel, viewModelManageKeys: ManageKeysViewModel) {
    val sshList by viewModel.ssh.collectAsState()
    val selectedDevices by viewModel.listDevices.collectAsState()
    val isActiveDialog by viewModel.isActiveDialog.collectAsState()
    val isActivePasswordDialog by viewModel.isActivePasswordDialog.collectAsState()

    SSHContent(
        sshList = sshList,
        selectedDevices = selectedDevices,
        onCardClick = { model ->
            if (selectedDevices.isNotEmpty()) {
                viewModel.addDeviceToList(model)
            } else if (model.password == null) {
                viewModel.toggleDialog(dialog = "password", id = model.id)
            } else {
                Log.d("SSHCARD", "$model")
            }
        },
        onCardLongClick = viewModel::addDeviceToList
    )

    when {
        isActiveDialog -> SSHDialog(viewModel, viewModelManageKeys)
        isActivePasswordDialog -> PasswordDialog(
            viewModel,
            TagTextFieldSSH.PASSWORD
        )
    }
}

@Composable
fun SSHContent(
    sshList: List<SSHModel>,
    selectedDevices: List<SSHModel>,
    onCardClick: (SSHModel) -> Unit,
    onCardLongClick: (SSHModel) -> Unit
) {
    LazyColumn {
        items(sshList) { element ->
            SSHCard(
                model = element,
                isSelected = selectedDevices.contains(element),
                onClick = onCardClick,
                onLongClick = onCardLongClick
            )
        }
    }
}

@PreviewScreen
@Composable
private fun SSHPagePreview() {
    val sshList = listOf(
        SSHModel(
            id = 0,
            username = "root",
            deviceName = "Home server",
            host = "192.168.0.10",
            port = "22",
            privateKey = null,
            password = null
        ),
        SSHModel(
            id = 1,
            username = "pi",
            deviceName = "Raspberry Pi",
            host = "192.168.0.11",
            port = "22",
            privateKey = null,
            password = "password"
        )
    )

    WoofOnTheme {
        SSHContent(
            sshList = sshList,
            selectedDevices = listOf(sshList.last()),
            onCardClick = {},
            onCardLongClick = {}
        )
    }
}
