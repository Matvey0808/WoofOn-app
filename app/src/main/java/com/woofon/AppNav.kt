package com.woofon

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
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
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import com.woofon.data.viewmodels.ManageKeysViewModel

object NavPage
object KeyPage

@Composable
fun AppNav(viewModelManageKeys: ManageKeysViewModel = viewModel()) {
    val backStack = remember { mutableStateListOf<Any>(NavPage) }

    NavDisplay(
        transitionSpec = { fadeIn(tween(300)) togetherWith ExitTransition.None },
        popTransitionSpec = { EnterTransition.None togetherWith fadeOut(tween(300)) },
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is NavPage -> NavEntry(key) {
                    NavPage(toContent = {
                        if (!backStack.contains(KeyPage)) {
                            backStack.add(KeyPage)
                        }
                    })
                }

                is KeyPage -> NavEntry(key) {
                    ManageKeysPage(
                        toContent = {
                            backStack.remove(KeyPage)
                        },
                        viewModel = viewModelManageKeys
                    )
                }

                else -> NavEntry(Unit) {
                    Text(
                        "Unknown route",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    )
}