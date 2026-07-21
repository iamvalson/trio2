package com.trio.accesslauncher.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "accessibility_settings")

private object Keys {
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val UI_SCALE = floatPreferencesKey("ui_scale")
    val HIGH_CONTRAST = booleanPreferencesKey("high_contrast_enabled")
    val TRUE_BLACK = booleanPreferencesKey("true_black_theme_enabled")
    val COLORBLIND_PALETTE = booleanPreferencesKey("colorblind_palette_enabled")
    val SIMPLIFIED_LAYOUT = booleanPreferencesKey("simplified_layout_enabled")
    val SPEAK_ON_TAP = booleanPreferencesKey("speak_on_tap_enabled")
    val VOICE_COMMAND = booleanPreferencesKey("voice_command_enabled")
    val VISUAL_ALERTS = booleanPreferencesKey("visual_alerts_enabled")
    val FLASH_BLINK = booleanPreferencesKey("flash_blink_enabled")
    val VIBRATION_PATTERNS = booleanPreferencesKey("vibration_patterns_enabled")
    val CALL_VIBRATION_PATTERN = stringPreferencesKey("call_vibration_pattern")
    val MESSAGE_VIBRATION_PATTERN = stringPreferencesKey("message_vibration_pattern")
    val OTHER_VIBRATION_PATTERN = stringPreferencesKey("other_vibration_pattern")
    val QUICK_PHRASE_SHORTCUT = booleanPreferencesKey("quick_phrase_shortcut_enabled")
}

private fun Preferences.vibrationPattern(key: Preferences.Key<String>, default: VibrationPattern): VibrationPattern =
    this[key]?.let { name -> runCatching { VibrationPattern.valueOf(name) }.getOrNull() } ?: default

private fun Preferences.toProfile() = AccessibilityProfile(
    uiScale = this[Keys.UI_SCALE] ?: 1f,
    highContrastEnabled = this[Keys.HIGH_CONTRAST] ?: false,
    trueBlackThemeEnabled = this[Keys.TRUE_BLACK] ?: false,
    colorblindPaletteEnabled = this[Keys.COLORBLIND_PALETTE] ?: false,
    simplifiedLayoutEnabled = this[Keys.SIMPLIFIED_LAYOUT] ?: false,
    speakOnTapEnabled = this[Keys.SPEAK_ON_TAP] ?: false,
    voiceCommandEnabled = this[Keys.VOICE_COMMAND] ?: false,
    visualAlertsEnabled = this[Keys.VISUAL_ALERTS] ?: false,
    flashBlinkEnabled = this[Keys.FLASH_BLINK] ?: false,
    vibrationPatternsEnabled = this[Keys.VIBRATION_PATTERNS] ?: false,
    callVibrationPattern = vibrationPattern(Keys.CALL_VIBRATION_PATTERN, VibrationPattern.LONG_PULSE),
    messageVibrationPattern = vibrationPattern(Keys.MESSAGE_VIBRATION_PATTERN, VibrationPattern.DOUBLE_PULSE),
    otherVibrationPattern = vibrationPattern(Keys.OTHER_VIBRATION_PATTERN, VibrationPattern.SHORT_PULSE),
    quickPhraseShortcutEnabled = this[Keys.QUICK_PHRASE_SHORTCUT] ?: false
)

private fun MutablePreferences.writeFrom(profile: AccessibilityProfile) {
    this[Keys.UI_SCALE] = profile.uiScale
    this[Keys.HIGH_CONTRAST] = profile.highContrastEnabled
    this[Keys.TRUE_BLACK] = profile.trueBlackThemeEnabled
    this[Keys.COLORBLIND_PALETTE] = profile.colorblindPaletteEnabled
    this[Keys.SIMPLIFIED_LAYOUT] = profile.simplifiedLayoutEnabled
    this[Keys.SPEAK_ON_TAP] = profile.speakOnTapEnabled
    this[Keys.VOICE_COMMAND] = profile.voiceCommandEnabled
    this[Keys.VISUAL_ALERTS] = profile.visualAlertsEnabled
    this[Keys.FLASH_BLINK] = profile.flashBlinkEnabled
    this[Keys.VIBRATION_PATTERNS] = profile.vibrationPatternsEnabled
    this[Keys.CALL_VIBRATION_PATTERN] = profile.callVibrationPattern.name
    this[Keys.MESSAGE_VIBRATION_PATTERN] = profile.messageVibrationPattern.name
    this[Keys.OTHER_VIBRATION_PATTERN] = profile.otherVibrationPattern.name
    this[Keys.QUICK_PHRASE_SHORTCUT] = profile.quickPhraseShortcutEnabled
}

/**
 * Single DataStore-backed source of truth for [AccessibilityProfile]. Every module's
 * settings live in one file/one Flow rather than one per module, because the central
 * settings screen (Phase 2) needs to read and write all of them together regardless
 * of which phase later implements the behavior behind each field.
 */
class SettingsRepository(private val context: Context) {

    val profile: Flow<AccessibilityProfile> = context.settingsDataStore.data.map { it.toProfile() }

    val onboardingCompleted: Flow<Boolean> =
        context.settingsDataStore.data.map { it[Keys.ONBOARDING_COMPLETED] ?: false }

    suspend fun updateProfile(transform: (AccessibilityProfile) -> AccessibilityProfile) {
        context.settingsDataStore.edit { prefs ->
            prefs.writeFrom(transform(prefs.toProfile()))
        }
    }

    /**
     * Applies each selected category's sensible defaults (additively, since onboarding
     * is multi-select) and marks onboarding done, in one atomic write.
     */
    suspend fun completeOnboarding(selections: Set<OnboardingCategory>) {
        context.settingsDataStore.edit { prefs ->
            var profile = prefs.toProfile()
            if (OnboardingCategory.LOW_VISION in selections) {
                profile = profile.copy(
                    uiScale = 1.3f,
                    simplifiedLayoutEnabled = true,
                    speakOnTapEnabled = true
                )
            }
            if (OnboardingCategory.HARD_OF_HEARING in selections) {
                profile = profile.copy(
                    visualAlertsEnabled = true,
                    vibrationPatternsEnabled = true
                )
            }
            if (OnboardingCategory.SPEECH_DIFFICULTY in selections) {
                profile = profile.copy(quickPhraseShortcutEnabled = true)
            }
            prefs.writeFrom(profile)
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }
}
