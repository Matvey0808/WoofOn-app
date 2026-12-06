package com.woofon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import com.woofon.data.viewmodels.MainViewModel
import com.woofon.theme.WoofOnTheme
import com.woofon.theme.isSystemInDarkTheme

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeMode = isSystemInDarkTheme(this)
            if (mainViewModel.selectedTheme.collectAsState().value != "System") {
                themeMode = mainViewModel.isDarkTheme.collectAsState().value
            } else {
                themeMode = isSystemInDarkTheme(this)
            }
            WoofOnTheme(themeMode) {
                AppNav()
            }
        }
    }
}
