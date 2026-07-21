package com.trio.accesslauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.trio.accesslauncher.ui.digest.NotificationDigestScreen
import com.trio.accesslauncher.ui.onboarding.OnboardingScreen
import com.trio.accesslauncher.ui.settings.SettingsScreen
import com.trio.accesslauncher.ui.speech.QuickPhraseBoardScreen
import com.trio.accesslauncher.ui.speech.TypeToSpeakScreen
import com.trio.accesslauncher.ui.theme.AccessLauncherTheme
import com.trio.accesslauncher.ui.theme.LocalAccessibilityProfile
import com.trio.accesslauncher.viewmodel.AppScreen
import com.trio.accesslauncher.viewmodel.LauncherViewModel
import com.trio.accesslauncher.viewmodel.NavigationViewModel
import com.trio.accesslauncher.viewmodel.NotificationDigestViewModel
import com.trio.accesslauncher.viewmodel.QuickPhraseViewModel
import com.trio.accesslauncher.viewmodel.SettingsViewModel

/**
 * Top-level screen gate: onboarding (first run only) -> launcher home/drawer, with
 * settings reachable from home, the notification digest reachable from settings, and
 * the Quick Phrase board reachable from either home (its own shortcut) or settings —
 * back unwinds one level at a time (Digest -> Settings -> Home; Type-to-Speak ->
 * Speech board -> Home). A plain `when` over one enum state, not Navigation-Compose —
 * six flat destinations don't need a nav graph, and it keeps this coursework app's
 * dependency surface small. The enum lives
 * in a ViewModel (NavigationViewModel), not local Compose state, so a repeated
 * Home press can reset it via MainActivity.onNewIntent the same way it resets
 * LauncherViewModel's drawer state.
 *
 * Also where the persisted [com.trio.accesslauncher.data.AccessibilityProfile] becomes
 * both the active Material theme and the [LocalAccessibilityProfile] every screen reads
 * from — one collection point instead of each screen re-subscribing to DataStore.
 */
@Composable
fun AppRoot(
    launcherViewModel: LauncherViewModel = viewModel(factory = LauncherViewModel.Factory),
    settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
    digestViewModel: NotificationDigestViewModel = viewModel(),
    quickPhraseViewModel: QuickPhraseViewModel = viewModel(factory = QuickPhraseViewModel.Factory),
    navigationViewModel: NavigationViewModel = viewModel()
) {
    val profile by settingsViewModel.profile.collectAsState()
    val onboardingCompleted by settingsViewModel.onboardingCompleted.collectAsState()
    val currentScreen by navigationViewModel.currentScreen.collectAsState()
    val context = LocalContext.current

    AccessLauncherTheme(profile = profile) {
        CompositionLocalProvider(LocalAccessibilityProfile provides profile) {
            // safeDrawingPadding keeps every screen's content clear of the status bar,
            // gesture nav bar, and display cutouts — enableEdgeToEdge() in MainActivity
            // draws behind those system bars, so without this, tap targets like the
            // Settings gear or the "All Apps" button could sit under a notch or the
            // gesture bar, which is exactly the kind of thing a low-vision or
            // motor-limited user can't tap around.
            Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                when (onboardingCompleted) {
                    null -> {
                        // Persisted value hasn't loaded yet; an empty frame beats a flash of onboarding.
                        Surface(modifier = Modifier.fillMaxSize()) {}
                    }
                    false -> {
                        OnboardingScreen(onComplete = settingsViewModel::completeOnboarding)
                    }
                    true -> when (currentScreen) {
                        AppScreen.HOME -> {
                            LauncherApp(
                                viewModel = launcherViewModel,
                                onOpenSettings = { navigationViewModel.navigateTo(AppScreen.SETTINGS) },
                                onOpenQuickPhrases = { navigationViewModel.navigateTo(AppScreen.SPEECH_BOARD) }
                            )
                        }
                        AppScreen.SETTINGS -> {
                            BackHandler { navigationViewModel.goHome() }
                            SettingsScreen(
                                profile = profile,
                                onProfileChange = settingsViewModel::updateProfile,
                                onBack = navigationViewModel::goHome,
                                onOpenDigest = { navigationViewModel.navigateTo(AppScreen.DIGEST) },
                                onOpenSpeechBoard = { navigationViewModel.navigateTo(AppScreen.SPEECH_BOARD) }
                            )
                        }
                        AppScreen.DIGEST -> {
                            BackHandler { navigationViewModel.navigateTo(AppScreen.SETTINGS) }
                            val entries by digestViewModel.entries.collectAsState()
                            NotificationDigestScreen(
                                entries = entries,
                                onBack = { navigationViewModel.navigateTo(AppScreen.SETTINGS) }
                            )
                        }
                        AppScreen.SPEECH_BOARD -> {
                            BackHandler { navigationViewModel.goHome() }
                            val phrases by quickPhraseViewModel.phrases.collectAsState()
                            QuickPhraseBoardScreen(
                                phrases = phrases,
                                onSpeak = quickPhraseViewModel::speak,
                                onSendMessage = { text -> context.startActivity(quickPhraseViewModel.messageIntent(text)) },
                                onAdd = quickPhraseViewModel::addPhrase,
                                onEdit = quickPhraseViewModel::updatePhrase,
                                onDelete = quickPhraseViewModel::deletePhrase,
                                onOpenTypeToSpeak = { navigationViewModel.navigateTo(AppScreen.TYPE_TO_SPEAK) },
                                onBack = navigationViewModel::goHome
                            )
                        }
                        AppScreen.TYPE_TO_SPEAK -> {
                            BackHandler { navigationViewModel.navigateTo(AppScreen.SPEECH_BOARD) }
                            TypeToSpeakScreen(
                                onSpeak = quickPhraseViewModel::speak,
                                onSaveAsPhrase = quickPhraseViewModel::addPhrase,
                                onBack = { navigationViewModel.navigateTo(AppScreen.SPEECH_BOARD) }
                            )
                        }
                    }
                }
            }
        }
    }
}
