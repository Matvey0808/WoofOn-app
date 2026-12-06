package com.woofon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.woofon.components.SettingsCard
import com.woofon.theme.WoofOnTheme

@Composable
fun SettingsPage() {
    SettingsContent()
}

@Composable
fun SettingsContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Spacer(Modifier.padding(vertical = 4.dp))
        SettingsCard(1)
        SettingsCard(2)
        SettingsCard(3)
    }
}

@PreviewScreen
@Composable
private fun SettingsPagePreview() {
    WoofOnTheme {
        SettingsContent()
    }
}