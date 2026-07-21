package com.trio.accesslauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trio.accesslauncher.ui.components.AppActionSheet
import com.trio.accesslauncher.ui.drawer.AppDrawerScreen
import com.trio.accesslauncher.ui.home.HomeScreen
import com.trio.accesslauncher.ui.theme.LocalAccessibilityProfile
import com.trio.accesslauncher.viewmodel.LauncherViewModel

/** Screen switcher + long-press action sheet, driven entirely by [LauncherViewModel.uiState]. */
@Composable
fun LauncherApp(
    onOpenSettings: () -> Unit,
    onOpenQuickPhrases: () -> Unit,
    viewModel: LauncherViewModel = viewModel(factory = LauncherViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speakOnTapEnabled = LocalAccessibilityProfile.current.speakOnTapEnabled

    // Only intercept back while the drawer is open, to return to favorites. With no
    // handler registered on the home screen itself, the system's default (no-op) home
    // back-press behavior applies, matching how every other launcher behaves.
    BackHandler(enabled = uiState.isDrawerOpen) { viewModel.goHome() }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreen(
            favoriteApps = uiState.favoriteApps,
            armedForSpeakId = uiState.armedForSpeakId,
            onAppTap = { app -> viewModel.onAppTap(app, speakOnTapEnabled) },
            onAppLongPress = viewModel::onAppLongPress,
            onOpenDrawer = viewModel::openDrawer,
            onOpenSettings = onOpenSettings,
            onOpenQuickPhrases = onOpenQuickPhrases,
            onStartVoiceCommand = viewModel::startVoiceCommand,
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = uiState.isDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            AppDrawerScreen(
                apps = uiState.drawerApps,
                searchQuery = uiState.searchQuery,
                armedForSpeakId = uiState.armedForSpeakId,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onAppTap = { app -> viewModel.onAppTap(app, speakOnTapEnabled) },
                onAppLongPress = viewModel::onAppLongPress,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    uiState.contextMenuTarget?.let { app ->
        AppActionSheet(
            app = app,
            isFavorite = uiState.favoriteApps.any { it.id == app.id },
            onDismiss = viewModel::dismissContextMenu,
            onOpen = {
                viewModel.openApp(app)
                viewModel.dismissContextMenu()
            },
            onToggleFavorite = {
                viewModel.toggleFavorite(app)
                viewModel.dismissContextMenu()
            },
            onAppInfo = {
                context.startActivity(viewModel.appInfoIntent(app))
                viewModel.dismissContextMenu()
            },
            onUninstall = {
                if (!app.isSystemApp) {
                    context.startActivity(viewModel.uninstallIntent(app))
                }
                viewModel.dismissContextMenu()
            }
        )
    }
}
