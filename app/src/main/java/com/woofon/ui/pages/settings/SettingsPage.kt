package com.woofon.ui.pages.settings

import androidx.appcompat.app.AppCompatDelegate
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Support
import androidx.compose.material.icons.sharp.Support
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.os.LocaleListCompat
import com.woofon.Language
import com.woofon.PreviewScreen
import com.woofon.ui.components.SettingsCard
import com.woofon.data.preferences.ThemeMode
import com.woofon.MainViewModel
import com.woofon.R
import com.woofon.theme.Typography
import com.woofon.theme.WoofOnTheme
import compose.icons.SimpleIcons
import compose.icons.simpleicons.Github

@Composable
fun SettingsPage(viewModelSettings: SettingsViewModel, viewModelMain: MainViewModel, toAboutPage: () -> Unit) {
    SettingsContent(
        toggleDialog = viewModelSettings::toggleDialog,
        isActiveThemeDialog = viewModelSettings.isActiveThemeDialog.collectAsState().value,
        isActiveLanguageDialog = viewModelSettings.isActiveLanguageDialog.collectAsState().value,
        selectedTheme = viewModelMain.selectedTheme.collectAsState().value,
        selectedLanguage = viewModelMain.selectedLanguage.collectAsState().value,
        switchingTheme = viewModelMain::switchingTheme,
        switchingLanguage = viewModelMain::switchingLanguage,
        toAboutPage = toAboutPage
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
    switchingLanguage: (String) -> Unit,
    toAboutPage: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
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
            Spacer(Modifier.padding(horizontal = 2.dp))
            Icon(
                modifier = Modifier.size(42.dp),
                imageVector = Icons.Default.ColorLens,
                contentDescription = null
            )
            Spacer(Modifier.padding(horizontal = 4.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.theme), style = Typography.titleMedium)
                Text(
                    text = if (selectedTheme.label == "Dark") stringResource(R.string.dark) else if (selectedTheme.label == "Light") stringResource(
                        R.string.light
                    ) else stringResource(R.string.system_theme),
                    style = Typography.titleSmall
                )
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
            Spacer(Modifier.padding(horizontal = 2.dp))
            Icon(
                modifier = Modifier.size(42.dp),
                imageVector = Icons.Default.Language,
                contentDescription = null
            )
            Spacer(Modifier.padding(horizontal = 4.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.language), style = Typography.titleMedium)
                Text(
                    text = if (selectedLanguage.label == "English") stringResource(R.string.english_language) else if (selectedLanguage.label == "Russian") stringResource(
                        R.string.russian_language
                    ) else stringResource(R.string.system_language),
                    style = Typography.titleSmall
                )
            }
        }
        Spacer(Modifier.padding(vertical = 12.dp))
        SettingsCard(
            1,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = {  }
                )
        ) {
            Spacer(Modifier.padding(horizontal = 2.dp))
            Icon(
                modifier = Modifier.size(42.dp),
                imageVector = Icons.Sharp.Support,
                contentDescription = null
            )
            Spacer(Modifier.padding(horizontal = 4.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.help_support), style = Typography.titleMedium)
                Text(
                    text = "Tg: @mutablevariable",
                    style = Typography.titleSmall
                )
            }
        }
        SettingsCard(
            2,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClick = { uriHandler.openUri("https://github.com/Matvey0808/WoofOn-app/issues") }
                )
        ) {
            Spacer(Modifier.padding(horizontal = 2.dp))
            Icon(
                modifier = Modifier.size(42.dp),
                imageVector = SimpleIcons.Github,
                contentDescription = null
            )
            Spacer(Modifier.padding(horizontal = 4.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text("GitHub", style = Typography.titleMedium)
                Text(
                    text = stringResource(R.string.github_text),
                    style = Typography.titleSmall
                )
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
                    onClick = { toAboutPage() }
                )
        ) {
            Spacer(Modifier.padding(horizontal = 2.dp))
            Icon(
                modifier = Modifier.size(42.dp),
                imageVector = Icons.Default.Info,
                contentDescription = null
            )
            Spacer(Modifier.padding(horizontal = 4.dp))
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.about), style = Typography.titleMedium)
                Text(
                    text = stringResource(R.string.about_text),
                    style = Typography.titleSmall
                )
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
        SettingsContent(
            {},
            false,
            false,
            ThemeMode.DARK,
            Language.ENGLISH,
            {},
            {},
            {}
        )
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
                Text(
                    stringResource(R.string.theme),
                    style = Typography.titleLarge,
                    modifier = Modifier.padding(12.dp)
                )
                Spacer(Modifier.padding(horizontal = 10.dp))
                radioOptions.forEach { theme ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedTheme == theme,
                            onClick = { switchingTheme(theme) }
                        )
                        Text(
                            text = if (theme.label == "Dark") stringResource(R.string.dark) else if (theme.label == "Light") stringResource(
                                R.string.light
                            ) else stringResource(R.string.system_theme),
                            style = Typography.titleMedium
                        )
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
    switchingLanguage: (String) -> Unit
) {
    val appLocales = AppCompatDelegate.getApplicationLocales()
    val currentLocaleTag = appLocales.get(0)?.toLanguageTag() ?: ""

    val radioOptions =
        listOf("en" to Language.ENGLISH, "ru" to Language.RUSSIAN, "" to Language.SYSTEM)
    Dialog({ toggleDialog(DialogSettings.LANGUAGE) }) {
        Card(
            modifier = Modifier.size(width = 210.dp, height = 240.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    stringResource(R.string.language),
                    style = Typography.titleLarge,
                    modifier = Modifier.padding(12.dp)
                )
                Spacer(Modifier.padding(4.dp))
                radioOptions.forEach { (tag, language) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentLocaleTag == tag,
                            onClick = {
                                switchingLanguage(tag)
                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(tag)
                                )
                            }
                        )
                        Text(
                            text = if (language.label == "English") stringResource(R.string.english_language) else if (language.label == "Russian") stringResource(
                                R.string.russian_language
                            ) else stringResource(R.string.system_language),
                            style = Typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
