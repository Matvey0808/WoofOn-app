package com.woofon

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.woofon.data.viewmodels.HomeViewModel
import com.woofon.data.viewmodels.MainViewModel
import com.woofon.data.viewmodels.ManageKeysViewModel
import com.woofon.data.viewmodels.Pages
import com.woofon.data.viewmodels.SSHViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavPage(
    mainViewModel: MainViewModel = viewModel(),
    viewModelHome: HomeViewModel = viewModel(),
    viewModelSSH: SSHViewModel = viewModel(),
    viewModelManageKeys: ManageKeysViewModel = viewModel(),
    toContent: () -> Unit
) {
    val id by mainViewModel.idPage.collectAsState()
    val selected by mainViewModel.selected.collectAsState()
    val pages = listOf<@Composable () -> Unit>(
        { HomePage(viewModel = viewModelHome) },
        { SSHPage(viewModelSSH, viewModelManageKeys) }
    )
    val isSelectHome by viewModelHome.isSelect.collectAsState()
    val isSelectSSH by viewModelSSH.isSelect.collectAsState()
    var isFabExpanded by remember { mutableStateOf(false) }
    val fabRotation by animateFloatAsState(
        targetValue = if (isFabExpanded) 45f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "fabRotation"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    AnimatedVisibility(
                        visible = !isSelectHome && !isSelectSSH,
                        enter = expandHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            expandFrom = Alignment.Start
                        ),
                        exit = shrinkHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            shrinkTowards = Alignment.Start
                        )
                    ) {
                        Text("WoofOn", style = MaterialTheme.typography.titleLarge)
                    }
                },
                navigationIcon = {
                    AnimatedVisibility(
                        visible = isSelectHome || isSelectSSH,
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
                            IconButton({
                                viewModelHome.isSelectDeviceCard(isBack = true)
                                viewModelSSH.isSelectDeviceCard(isBack = true)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = null
                                )
                            }
                            Spacer(Modifier.padding(horizontal = 8.dp))
                            Text(
                                text = if (isSelectHome) "${viewModelHome.listDevices.collectAsState().value.size}" else if (isSelectSSH) "${viewModelSSH.listDevices.collectAsState().value.size}" else "0",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                },
                actions = {
                    AnimatedVisibility(
                        visible = isSelectHome || isSelectSSH,
                        enter = expandHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            expandFrom = Alignment.Start
                        ),
                        exit = shrinkHorizontally(
                            animationSpec = tween(durationMillis = 300),
                            shrinkTowards = Alignment.Start
                        )
                    ) {
                        Row {
                            IconButton(
                                onClick = {
                                    viewModelHome.listDevices.value.singleOrNull()
                                        ?.let(viewModelHome::editDeviceCard)
                                    viewModelSSH.listDevices.value.singleOrNull()
                                        ?.let(viewModelSSH::editSSHCard)
                                },
                                enabled = viewModelHome.listDevices.collectAsState().value.size == 1 || viewModelSSH.listDevices.collectAsState().value.size == 1
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit"
                                )
                            }
                            IconButton(
                                {
                                    viewModelHome.deleteDeviceCard(viewModelHome.listDevices.value.map { it.id })
                                    viewModelSSH.deleteDevice(viewModelSSH.listDevices.value)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                    if (mainViewModel.idPage.collectAsState().value == 1) {
                        IconButton({
                            toContent()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
            ) {
                NavigationBarItem(
                    selected = selected == Pages.WOL,
                    onClick = { mainViewModel.navigationPage(0) },
                    icon = { Icon(Icons.Default.Devices, contentDescription = null) },
                    label = {
                        Text(
                            "WOL",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                    }
                )
                NavigationBarItem(
                    selected = selected == Pages.SSH,
                    onClick = { mainViewModel.navigationPage(1) },
                    icon = { Icon(Icons.Default.SettingsRemote, contentDescription = null) },
                    label = {
                        Text(
                            "SSH",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                    }
                )
            }
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                AnimatedVisibility(
                    visible = isFabExpanded,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    SmallFloatingActionButton(
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp
                        ),
                        onClick = {
                            isFabExpanded = false
                            if (id == 0) {
                                viewModelHome.toggleDialog()
                            } else if (id == 1) {
                                viewModelSSH.toggleDialog("add", viewModelSSH.currentId.value)
                            }
                        },
                        modifier = Modifier.padding(bottom = 16.dp),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Icon(
                            imageVector = Icons.Default.Devices,
                            contentDescription = "Add device"
                        )
                    }
                }
                AnimatedVisibility(
                    visible = isFabExpanded,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    SmallFloatingActionButton(
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp
                        ),
                        onClick = {
                            isFabExpanded = false
                            toContent()
                        },
                        modifier = Modifier.padding(bottom = 16.dp),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "Keys"
                        )
                    }
                }
                FloatingActionButton(
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        focusedElevation = 0.dp,
                        hoveredElevation = 0.dp
                    ),
                    onClick = { isFabExpanded = !isFabExpanded },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.rotate(fabRotation)
                    )
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = id,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
                fadeIn(animationSpec = tween(durationMillis = 300)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 300))
            },
            label = "pageFade"
        ) { page ->
            pages[page]()
        }
    }
}
