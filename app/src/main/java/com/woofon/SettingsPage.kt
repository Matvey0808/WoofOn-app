package com.woofon

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Pages
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.woofon.components.SettingsCard
import com.woofon.data.preferences.ThemeMode
import com.woofon.data.viewmodels.MainViewModel
import com.woofon.data.viewmodels.SettingsViewModel
import com.woofon.theme.Typography
import com.woofon.theme.WoofOnTheme

@Composable
fun SettingsPage(viewModelSettings: SettingsViewModel, viewModelMain: MainViewModel) {
    SettingsContent(
        toggleDialog = viewModelSettings::toggleDialog,
        isActiveDialog = viewModelSettings.isActiveDialog.collectAsState().value,
        selectedTheme = viewModelMain.selectedTheme.collectAsState().value,
        switchingTheme = viewModelMain::switchingTheme
    )
}

@Composable
fun SettingsContent(
    toggleDialog: () -> Unit,
    isActiveDialog: Boolean,
    selectedTheme: ThemeMode,
    switchingTheme: (ThemeMode) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Spacer(Modifier.padding(vertical = 4.dp))
        SettingsCard(
            2,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = { toggleDialog() }
                )
        ) {
            Icon(
                modifier = Modifier.size(42.dp),
                imageVector = Icons.Default.ColorLens,
                contentDescription = null
            )
            Spacer(Modifier.padding(horizontal = 2.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text("Theme", fontWeight = FontWeight.Bold)
                Text(selectedTheme.label, fontSize = 14.sp)
            }
        }
        when {
            isActiveDialog -> {
                SwitchingThemeDialog(toggleDialog, selectedTheme, switchingTheme)
            }
        }
    }
}

@PreviewScreen
@Composable
private fun SettingsPagePreview() {
    WoofOnTheme {
        SettingsContent({}, false, ThemeMode.DARK, {})
    }
}

@Composable
fun SwitchingThemeDialog(
    toggleDialog: () -> Unit,
    selectedTheme: ThemeMode,
    switchingTheme: (ThemeMode) -> Unit
) {
    val radioOptions = listOf(ThemeMode.DARK, ThemeMode.LIGHT, ThemeMode.SYSTEM)
    Dialog(toggleDialog) {
        Card(
            modifier = Modifier.size(width = 210.dp, height = 240.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Text("Theme", style = Typography.titleLarge, modifier = Modifier.padding(12.dp))
                Spacer(Modifier.padding(4.dp))
                radioOptions.forEach { theme ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedTheme == theme,
                            onClick = { switchingTheme(theme) }
                        )
                        Text(theme.label, style = Typography.titleMedium)
                    }
                }
            }
        }
    }
}