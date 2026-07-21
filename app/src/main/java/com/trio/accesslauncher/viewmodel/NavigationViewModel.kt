package com.trio.accesslauncher.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class AppScreen { HOME, SETTINGS, DIGEST, SPEECH_BOARD, TYPE_TO_SPEAK }

/**
 * Tracks which top-level screen AppRoot shows. A ViewModel rather than plain
 * Compose-local state so MainActivity.onNewIntent can force it back to HOME on
 * repeated Home presses/gestures — the same reason LauncherViewModel.goHome() exists
 * for the drawer/favorites state. Without this, pressing Home while on Settings or the
 * digest screen would leave the user stranded there instead of landing on favorites.
 */
class NavigationViewModel : ViewModel() {
    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun goHome() {
        _currentScreen.value = AppScreen.HOME
    }
}
