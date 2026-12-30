package com.woofon

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.woofon.ui.pages.about.AboutPage
import com.woofon.ui.pages.managekeys.ManageKeysViewModel
import com.woofon.ui.pages.managekeys.ManageKeysPage
import kotlinx.serialization.Serializable

@Serializable
data object NavPage : NavKey
@Serializable
data object KeyPage : NavKey
@Serializable
object AboutPage : NavKey

@Composable
fun AppNav(viewModelManageKeys: ManageKeysViewModel = viewModel()) {
    val backStack = rememberNavBackStack(NavPage)

    NavDisplay(
        transitionSpec = { fadeIn(tween(300)) togetherWith ExitTransition.None },
        popTransitionSpec = { EnterTransition.None togetherWith fadeOut(tween(300)) },
        predictivePopTransitionSpec = { EnterTransition.None togetherWith fadeOut(tween(300)) },
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider(
            fallback = { key ->
                NavEntry(key) {
                    Text(
                        "Unknown route",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        ) {
            entry<NavPage> {
                NavPage(
                    toContent = {
                        if (!backStack.contains(KeyPage)) {
                            backStack.add(KeyPage)
                        }
                    },
                    toAboutPage = {
                        if (!backStack.contains(AboutPage)) {
                            backStack.add(AboutPage)
                        }
                    }
                )
            }
            entry<KeyPage> {
                ManageKeysPage(
                    toContent = {
                        backStack.remove(KeyPage)
                    },
                    viewModel = viewModelManageKeys
                )
            }
            entry<AboutPage> {
                AboutPage()
            }
        }
    )
}