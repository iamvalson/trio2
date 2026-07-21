package com.trio.accesslauncher.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.AccessibilityProfile
import com.trio.accesslauncher.service.VibrationPlayer
import com.trio.accesslauncher.ui.components.NotificationAccessRow
import com.trio.accesslauncher.ui.components.SettingSectionHeader
import com.trio.accesslauncher.ui.components.SettingSliderRow
import com.trio.accesslauncher.ui.components.SettingSwitchRow
import com.trio.accesslauncher.ui.components.VibrationPatternRow
import com.trio.accesslauncher.ui.components.VoiceNavAccessibilityRow
import com.trio.accesslauncher.ui.theme.minTouchTarget
import kotlin.math.roundToInt

/**
 * Every toggle/slider across Modules A-C in one place, grouped by category, always
 * overridable regardless of what onboarding picked. Persistence and live effect on
 * this screen itself are immediate (state flows straight from DataStore via
 * SettingsViewModel); each module wires up the *behavior* behind its own fields in
 * its own phase.
 */
@Composable
fun SettingsScreen(
    profile: AccessibilityProfile,
    onProfileChange: ((AccessibilityProfile) -> AccessibilityProfile) -> Unit,
    onBack: () -> Unit,
    onOpenDigest: () -> Unit,
    onOpenSpeechBoard: () -> Unit
) {
    val context = LocalContext.current
    val vibrationPlayer = remember(context) { VibrationPlayer(context.applicationContext) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Accessibility Settings",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            LazyColumn(modifier = Modifier.padding(horizontal = 24.dp)) {
                item { SettingSectionHeader("Vision") }
                item {
                    SettingSliderRow(
                        title = "UI scale",
                        valueLabel = "${(profile.uiScale * 100).roundToInt()}%",
                        value = profile.uiScale,
                        valueRange = 0.85f..2f,
                        onValueChange = { scale -> onProfileChange { it.copy(uiScale = scale) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "High-contrast theme",
                        description = "Stronger foreground/background contrast",
                        checked = profile.highContrastEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(highContrastEnabled = checked) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "True black dark theme",
                        description = "Pure black background to save OLED power and reduce glare",
                        checked = profile.trueBlackThemeEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(trueBlackThemeEnabled = checked) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "Colorblind-safe palette",
                        description = "Deuteranopia-friendly colors",
                        checked = profile.colorblindPaletteEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(colorblindPaletteEnabled = checked) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "Simplified single-column layout",
                        description = "Favorites shown as a vertical list instead of a grid",
                        checked = profile.simplifiedLayoutEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(simplifiedLayoutEnabled = checked) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "Speak app name on tap",
                        description = "First tap speaks the app's name; tap again to open it",
                        checked = profile.speakOnTapEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(speakOnTapEnabled = checked) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "Voice command app launch",
                        description = "Say an app's name to open it",
                        checked = profile.voiceCommandEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(voiceCommandEnabled = checked) } }
                    )
                }
                item { VoiceNavAccessibilityRow() }

                item { SettingSectionHeader("Hearing") }
                item { NotificationAccessRow() }
                item {
                    SettingSwitchRow(
                        title = "Visual alert overlay",
                        description = "Full-screen visual alert for calls and notifications",
                        checked = profile.visualAlertsEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(visualAlertsEnabled = checked) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "Camera flash blink alert",
                        description = "Blink the torch for incoming calls and notifications",
                        checked = profile.flashBlinkEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(flashBlinkEnabled = checked) } }
                    )
                }
                item {
                    SettingSwitchRow(
                        title = "Custom vibration patterns",
                        description = "Distinct patterns for calls, messages, and other alerts",
                        checked = profile.vibrationPatternsEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(vibrationPatternsEnabled = checked) } }
                    )
                }
                if (profile.vibrationPatternsEnabled) {
                    item {
                        VibrationPatternRow(
                            label = "Calls",
                            selected = profile.callVibrationPattern,
                            onSelect = { pattern -> onProfileChange { it.copy(callVibrationPattern = pattern) } },
                            onTest = vibrationPlayer::play
                        )
                    }
                    item {
                        VibrationPatternRow(
                            label = "Messages",
                            selected = profile.messageVibrationPattern,
                            onSelect = { pattern -> onProfileChange { it.copy(messageVibrationPattern = pattern) } },
                            onTest = vibrationPlayer::play
                        )
                    }
                    item {
                        VibrationPatternRow(
                            label = "Other notifications",
                            selected = profile.otherVibrationPattern,
                            onSelect = { pattern -> onProfileChange { it.copy(otherVibrationPattern = pattern) } },
                            onTest = vibrationPlayer::play
                        )
                    }
                }
                item {
                    Button(
                        onClick = onOpenDigest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .minTouchTarget()
                    ) {
                        Text("View Notification Digest")
                    }
                }

                item { SettingSectionHeader("Speech") }
                item {
                    SettingSwitchRow(
                        title = "Quick Phrases shortcut on Home",
                        description = "Adds a shortcut to your saved phrases on the home screen",
                        checked = profile.quickPhraseShortcutEnabled,
                        onCheckedChange = { checked -> onProfileChange { it.copy(quickPhraseShortcutEnabled = checked) } }
                    )
                }
                item {
                    Button(
                        onClick = onOpenSpeechBoard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .minTouchTarget()
                    ) {
                        Text("Open Quick Phrase Board")
                    }
                }
            }
        }
    }
}
