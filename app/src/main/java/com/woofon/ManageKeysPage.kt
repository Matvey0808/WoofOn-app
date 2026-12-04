package com.woofon

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.woofon.components.AddKeyDialog
import com.woofon.components.KeyCard
import com.woofon.data.viewmodels.ManageKeysViewModel
import com.woofon.data.viewmodels.models.KeyModel
import com.woofon.theme.WoofOnTheme
import kotlinx.coroutines.flow.update

@Composable
fun ManageKeysPage(
    toContent: () -> Unit,
    viewModel: ManageKeysViewModel,
) {
    val context = LocalContext.current
    val uriFile = viewModel.listFilesUri
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            uriFile.update { it + uri }
            viewModel.toggleDialog()
        }
    }

    val readUriFile = uriFile.collectAsState().value.map { uri ->
        uri?.let { uriString ->
            try {
                context.contentResolver.openInputStream(uriString)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        } ?: "Uri is empty"
    }

    val listKeys by viewModel.listKeys.collectAsState()

    ManageKeysContent(
        listKeys = listKeys,
        toContent = toContent,
        onAddClick = { filePicker.launch("*/*") }
    )

    when {
        viewModel.isActiveDialog.collectAsState().value -> AddKeyDialog(
            viewModel,
            readUriFile.lastOrNull().orEmpty()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageKeysContent(
    listKeys: List<KeyModel>,
    toContent: () -> Unit,
    onAddClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SSH keys", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton({
                        toContent()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onAddClick,
                containerColor = MaterialTheme.colorScheme.surface,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn {
                items(listKeys) { element ->
                    KeyCard(element)
                }
            }
        }
    }
}

@PreviewScreen
@Composable
private fun ManageKeysPagePreview() {
    WoofOnTheme {
        ManageKeysContent(
            listKeys = listOf(
                KeyModel(
                    title = "Work key",
                    content = "-----BEGIN OPENSSH PRIVATE KEY-----"
                ),
                KeyModel(
                    title = "Home key",
                    content = "-----BEGIN OPENSSH PRIVATE KEY-----"
                )
            ),
            toContent = {},
            onAddClick = {}
        )
    }
}
