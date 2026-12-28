package com.woofon.ui.pages.managekeys

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.woofon.PreviewScreen
import com.woofon.R
import com.woofon.ui.components.AddKeyDialog
import com.woofon.ui.components.EmptyListPlaceholder
import com.woofon.ui.components.KeyCard
import com.woofon.data.models.KeyModel
import com.woofon.theme.WoofOnTheme
import kotlinx.coroutines.flow.update

private val ALLOWED_KEY_EXTENSIONS = setOf("pub", "txt", "pem", "key")

private fun isAllowedKeyFile(context: Context, uri: Uri): Boolean {
    val fileName = runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index != -1 && cursor.moveToFirst()) cursor.getString(index) else null
        }
    }.getOrNull() ?: uri.lastPathSegment.orEmpty()

    val extension = fileName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
    return extension in ALLOWED_KEY_EXTENSIONS
}

@Composable
fun ManageKeysPage(
    toContent: () -> Unit,
    viewModel: ManageKeysViewModel,
) {
    val context = LocalContext.current
    val uriFile = viewModel.listFilesUri
    val toast_text = stringResource(R.string.manage_keys_toast)
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            if (isAllowedKeyFile(context, uri)) {
                uriFile.update { it + uri }
                viewModel.toggleDialog()
            } else {
                Toast.makeText(
                    context,
                    toast_text,
                    Toast.LENGTH_LONG
                ).show()
            }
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
    val selectedKeys by viewModel.listKeysSelected.collectAsState()
    val isSelect by viewModel.isSelect.collectAsState()

    ManageKeysContent(
        listKeys = listKeys,
        selectedKeys = selectedKeys,
        isSelect = isSelect,
        toContent = {
            if (isSelect) viewModel.isSelectKeyCard(true) else toContent()
        },
        onAddClick = { filePicker.launch("*/*") },
        onKeyClick = { key ->
            if (selectedKeys.isNotEmpty()) viewModel.addKeyToList(key)
        },
        onKeyLongClick = viewModel::addKeyToList,
        onDeleteClick = { viewModel.deleteKeys(selectedKeys) }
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
    selectedKeys: List<KeyModel>,
    isSelect: Boolean,
    toContent: () -> Unit,
    onAddClick: () -> Unit,
    onKeyClick: (KeyModel) -> Unit,
    onKeyLongClick: (KeyModel) -> Unit,
    onDeleteClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    AnimatedVisibility(
                        visible = !isSelect,
                        enter = expandHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            expandFrom = Alignment.Start
                        ),
                        exit = shrinkHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            shrinkTowards = Alignment.Start
                        )
                    ) {
                        Text(stringResource(R.string.ssh_keys), style = MaterialTheme.typography.titleLarge)
                    }
                },
                navigationIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton({
                            toContent()
                        }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = null
                            )
                        }
                        AnimatedVisibility(
                            visible = isSelect,
                            enter = expandHorizontally(
                                animationSpec = tween(durationMillis = 300),
                                expandFrom = Alignment.Start
                            ),
                            exit = shrinkHorizontally(
                                animationSpec = tween(durationMillis = 300),
                                shrinkTowards = Alignment.Start
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.padding(horizontal = 8.dp))
                                Text(
                                    "${selectedKeys.size}",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                },
                actions = {
                    AnimatedVisibility(
                        visible = isSelect,
                        enter = expandHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            expandFrom = Alignment.End
                        ) + fadeIn(),
                        exit = shrinkHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            shrinkTowards = Alignment.End
                        ) + fadeOut()
                    ) {
                        IconButton(onClick = onDeleteClick) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete"
                            )
                        }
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
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn {
                    items(listKeys) { element ->
                        KeyCard(
                            model = element,
                            isSelected = selectedKeys.contains(element),
                            onClick = onKeyClick,
                            onLongClick = onKeyLongClick
                        )
                    }
                }
                if (listKeys.isEmpty()) {
                    EmptyListPlaceholder(
                        text = stringResource(R.string.empty_keys_list),
                        modifier = Modifier.fillMaxSize()
                    )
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
            selectedKeys = emptyList(),
            isSelect = false,
            toContent = {},
            onAddClick = {},
            onKeyClick = {},
            onKeyLongClick = {},
            onDeleteClick = {}
        )
    }
}
