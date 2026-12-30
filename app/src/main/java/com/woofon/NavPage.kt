package com.woofon

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.woofon.ui.components.DeviceCard
import com.woofon.ui.pages.home.HomeViewModel
import com.woofon.ui.pages.managekeys.ManageKeysViewModel
import com.woofon.ui.pages.ssh.SSHViewModel
import com.woofon.ui.pages.settings.SettingsViewModel
import com.woofon.data.models.DeviceModel
import com.woofon.data.models.SSHModel
import com.woofon.theme.WoofOnTheme
import com.woofon.ui.pages.home.HomeContent
import com.woofon.ui.pages.home.HomePage
import com.woofon.ui.pages.settings.SettingsPage
import com.woofon.ui.pages.ssh.SSHPage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavPage(
    mainViewModel: MainViewModel = viewModel(),
    viewModelHome: HomeViewModel = viewModel(),
    viewModelSSH: SSHViewModel = viewModel(),
    viewModelManageKeys: ManageKeysViewModel = viewModel(),
    viewModelSettings: SettingsViewModel = viewModel(),
    toContent: () -> Unit,
    toAboutPage: () -> Unit
) {
    val id by mainViewModel.idPage.collectAsState()
    val selected by mainViewModel.selected.collectAsState()
    val pages = listOf<@Composable () -> Unit>(
        { HomePage(viewModel = viewModelHome) },
        { SSHPage(viewModelSSH, viewModelManageKeys) },
        { SettingsPage(viewModelSettings, mainViewModel, toAboutPage) }
    )
    val isSelectHome by viewModelHome.isSelect.collectAsState()
    val isSelectSSH by viewModelSSH.isSelect.collectAsState()
    val isFabExpanded = remember { mutableStateOf(false) }
    val fabRotation by animateFloatAsState(
        targetValue = if (isFabExpanded.value) 45f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "fabRotation"
    )

    NavPageContent(
        isSelectHome = isSelectHome,
        isSelectSSH = isSelectSSH,
        isSelectDeviceCardHome = viewModelHome::isSelectDeviceCard,
        isSelectDeviceCardSSH = viewModelSSH::isSelectDeviceCard,
        listDevicesHome = viewModelHome.listDevices.collectAsState().value,
        listDevicesSSH = viewModelSSH.listDevices.collectAsState().value,
        editDevice = viewModelHome::editDeviceCard,
        editSSH = viewModelSSH::editSSHCard,
        deleteDevice = viewModelHome::deleteDeviceCard,
        deleteSSH = viewModelSSH::deleteDevice,
        selectedPage = selected,
        indexPage = mainViewModel::navigationPage,
        isFabExpanded = isFabExpanded,
        id = id,
        toggleDialogHome = viewModelHome::toggleDialog,
        toggleDialogSSH = viewModelSSH::toggleDialog,
        currentIdSSH = viewModelSSH.currentId.collectAsState().value,
        toContent = toContent,
        fabRotation = fabRotation,
        pages = pages
    )
}

@ExperimentalMaterial3Api
@Composable
private fun NavPageContent(
    isSelectHome: Boolean,
    isSelectSSH: Boolean,
    isSelectDeviceCardHome: (Boolean) -> Unit,
    isSelectDeviceCardSSH: (Boolean) -> Unit,
    listDevicesHome: List<DeviceModel>,
    listDevicesSSH: List<SSHModel>,
    editDevice: (DeviceModel) -> Unit,
    editSSH: (SSHModel) -> Unit,
    deleteDevice: (List<Int>) -> Unit,
    deleteSSH: (List<SSHModel>) -> Unit,
    selectedPage: Pages,
    indexPage: (Int) -> Unit,
    isFabExpanded: MutableState<Boolean>,
    id: Int,
    toggleDialogHome: () -> Unit,
    toggleDialogSSH: (String, Int) -> Unit,
    currentIdSSH: Int,
    toContent: () -> Unit,
    fabRotation: Float,
    pages: List<@Composable () -> Unit>
) {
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
                        var navCount by remember { mutableIntStateOf(0) }
                        val titleByKey = remember { mutableStateMapOf<Int, String>() }
                        val settings_text = stringResource(R.string.settings_navbar)

                        remember(id) {
                            navCount++
                            titleByKey[navCount] = when (id) {
                                0 -> "WoofOn"
                                1 -> "SSH"
                                else -> settings_text
                            }
                        }

                        AnimatedContent(
                            targetState = navCount,
                            transitionSpec = {
                                (
                                    slideInHorizontally(
                                        animationSpec = tween(durationMillis = 700)
                                    ) { fullWidth -> -fullWidth } +
                                        fadeIn(
                                            animationSpec = tween(
                                                durationMillis = 1350,
                                                delayMillis = 250,
                                                easing = FastOutSlowInEasing
                                            )
                                        )
                                    ).togetherWith(
                                        fadeOut(animationSpec = tween(durationMillis = 100))
                                    )
                            },
                            label = "appBarTitleFade"
                        ) { key ->
                            Text(
                                text = titleByKey[key].orEmpty(),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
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
                                isSelectDeviceCardHome(true)
                                isSelectDeviceCardSSH(true)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = null
                                )
                            }
                            Spacer(Modifier.padding(horizontal = 8.dp))
                            Text(
                                text = if (isSelectHome) "${listDevicesHome.size}" else if (isSelectSSH) "${listDevicesSSH.size}" else "0",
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
                                    listDevicesHome.singleOrNull()?.let { device ->
                                        editDevice(device)
                                    }
                                    listDevicesSSH.singleOrNull()?.let { ssh ->
                                        editSSH(ssh)
                                    }
                                },
                                enabled = listDevicesHome.size == 1 || listDevicesSSH.size == 1
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit"
                                )
                            }
                            IconButton(
                                {
                                    deleteDevice(listDevicesHome.map { it.id })
                                    deleteSSH(listDevicesSSH)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
            ) {
                NavigationBarItem(
                    selected = selectedPage == Pages.WOL,
                    onClick = { indexPage(0) },
                    icon = { Icon(Icons.Default.Devices, contentDescription = null) },
                    label = {
                        Text(
                            "WOL",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                    }
                )
                NavigationBarItem(
                    selected = selectedPage == Pages.SSH,
                    onClick = { indexPage(1) },
                    icon = { Icon(Icons.Default.SettingsRemote, contentDescription = null) },
                    label = {
                        Text(
                            "SSH",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                    }
                )
                NavigationBarItem(
                    selected = selectedPage == Pages.SETTINGS,
                    onClick = { indexPage(2) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = {
                        Text(
                            stringResource(R.string.settings_navbar),
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp)
                        )
                    }
                )
            }
        },
        floatingActionButton = {
            if (selectedPage != Pages.SETTINGS) {
                Column(horizontalAlignment = Alignment.End) {
                    AnimatedVisibility(
                        visible = isFabExpanded.value,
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
                                isFabExpanded.value = false
                                if (id == 0) {
                                    toggleDialogHome()
                                } else if (id == 1) {
                                    toggleDialogSSH("add", currentIdSSH)
                                }
                            },
                            modifier = Modifier.padding(bottom = 16.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Devices,
                                contentDescription = "Add device"
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = isFabExpanded.value,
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
                                isFabExpanded.value = false
                                toContent()
                            },
                            modifier = Modifier.padding(bottom = 16.dp),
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
                        onClick = { isFabExpanded.value = !isFabExpanded.value },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            modifier = Modifier.rotate(fabRotation)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = id,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
                fadeIn(tween(durationMillis = 400)) togetherWith fadeOut(tween(durationMillis = 400))
            },
            label = "pageFade"
        ) { page ->
            pages[page]()
        }
    }
}

@ExperimentalMaterial3Api
@PreviewScreen
@Composable
private fun NavPagePreview() {
    val isFabExpanded = remember { mutableStateOf(false) }
    val fabRotation by animateFloatAsState(
        targetValue = if (isFabExpanded.value) 45f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "fabRotation"
    )
    WoofOnTheme {
        NavPageContent(
            isSelectHome = false,
            isSelectSSH = false,
            isSelectDeviceCardHome = {},
            isSelectDeviceCardSSH = {},
            listDevicesHome = listOf(),
            listDevicesSSH = listOf(),
            editDevice = {},
            editSSH = {},
            deleteDevice = {},
            deleteSSH = {},
            selectedPage = Pages.WOL,
            indexPage = {},
            isFabExpanded = isFabExpanded,
            id = 0,
            toggleDialogHome = {},
            toggleDialogSSH = { _, _ -> },
            currentIdSSH = 0,
            toContent = {},
            fabRotation = fabRotation,
            pages = listOf(
                {
                    HomeContent(
                        devices = listOf(
                            DeviceModel(
                                id = 0,
                                title = "My PC",
                                macAddress = "33:33:33:44:44:44",
                                broadcastAddress = "198.168.0.3",
                                port = 9
                            ),
                            DeviceModel(
                                id = 0,
                                title = "My Laptop",
                                macAddress = "11:11:11:55:55:55",
                                broadcastAddress = "127.0.0.1",
                                port = 9
                            )
                        ),
                        itemContent = { items ->
                            DeviceCard(
                                deviceModel = items,
                                sizeDeviceList = 0,
                                addDeviceToList = {},
                                listDevices = listOf()
                            )
                        }
                    )
                }
            )
        )
    }
}