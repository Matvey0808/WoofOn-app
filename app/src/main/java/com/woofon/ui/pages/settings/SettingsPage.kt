package com.woofon.ui.pages.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.woofon.PreviewScreen
import com.woofon.ui.components.SettingsCard
import com.woofon.data.preferences.ThemeMode
import com.woofon.MainViewModel
import com.woofon.data.preferences.Language
import com.woofon.theme.Typography
import com.woofon.theme.WoofOnTheme

@Composable
fun SettingsPage(viewModelSettings: SettingsViewModel, viewModelMain: MainViewModel) {
    SettingsContent(
        toggleDialog = viewModelSettings::toggleDialog,
        isActiveThemeDialog = viewModelSettings.isActiveThemeDialog.collectAsState().value,
        isActiveLanguageDialog = viewModelSettings.isActiveLanguageDialog.collectAsState().value,
        selectedTheme = viewModelMain.selectedTheme.collectAsState().value,
        selectedLanguage = viewModelMain.selectedLanguage.collectAsState().value,
        switchingTheme = viewModelMain::switchingTheme,
        switchingLanguage = viewModelMain::switchingLanguage
    )
}

@Composable
fun SettingsContent(
    toggleDialog: (DialogSettings) -> Unit,
    isActiveThemeDialog: Boolean,
    isActiveLanguageDialog: Boolean,
    selectedTheme: ThemeMode,
    selectedLanguage: Language,
    switchingTheme: (ThemeMode) -> Unit,
    switchingLanguage: (Language) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Spacer(Modifier.padding(vertical = 4.dp))
        SettingsCard(
            1,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = { toggleDialog(DialogSettings.THEME) }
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
        SettingsCard(
            3,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = { toggleDialog(DialogSettings.LANGUAGE) }
                )
        ) {
            Icon(
                modifier = Modifier.size(42.dp),
                imageVector = Icons.Default.Language,
                contentDescription = null
            )
            Spacer(Modifier.padding(horizontal = 2.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text("Language", fontWeight = FontWeight.Bold)
                Text(selectedLanguage.label, fontSize = 14.sp)
            }
        }
        when {
            isActiveThemeDialog -> {
                SwitchingThemeDialog(toggleDialog, selectedTheme, switchingTheme)
            }
        }
        when {
            isActiveLanguageDialog -> {
                SwitchingLanguage(toggleDialog, selectedLanguage, switchingLanguage)
            }
        }
    }
}

@PreviewScreen
@Composable
private fun SettingsPagePreview() {
    WoofOnTheme {
        SettingsContent({}, false, false, ThemeMode.DARK, Language.ENGLISH, {}, {})
    }
}

@Composable
fun SwitchingThemeDialog(
    toggleDialog: (DialogSettings) -> Unit,
    selectedTheme: ThemeMode,
    switchingTheme: (ThemeMode) -> Unit
) {
    val radioOptions = listOf(ThemeMode.DARK, ThemeMode.LIGHT, ThemeMode.SYSTEM)
    Dialog({ toggleDialog(DialogSettings.THEME) }) {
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

@Composable
fun SwitchingLanguage(
    toggleDialog: (DialogSettings) -> Unit,
    selectedLanguage: Language,
    switchingLanguage: (Language) -> Unit
) {
    val radioOptions = listOf(Language.ENGLISH, Language.RUSSIAN)
    Dialog({ toggleDialog(DialogSettings.LANGUAGE) }) {
        Card(
            modifier = Modifier.size(width = 210.dp, height = 240.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Text("Language", style = Typography.titleLarge, modifier = Modifier.padding(12.dp))
                Spacer(Modifier.padding(4.dp))
                radioOptions.forEach { language ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedLanguage == language,
                            onClick = { switchingLanguage(language) }
                        )
                        Text(language.label, style = Typography.titleMedium)
                    }
                }
            }
        }
    }
}