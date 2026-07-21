package com.trio.accesslauncher.data

/**
 * Every accessibility setting in the app, in one place, regardless of which phase
 * implements the behavior it controls. Modules A-C (Phases 3-5) read this profile to
 * decide how to render/behave; the onboarding wizard and the central settings screen
 * (Phase 2) are the only two things that write it.
 */
data class AccessibilityProfile(
    // Module A — Vision
    val uiScale: Float = 1f,
    val highContrastEnabled: Boolean = false,
    val trueBlackThemeEnabled: Boolean = false,
    val colorblindPaletteEnabled: Boolean = false,
    val simplifiedLayoutEnabled: Boolean = false,
    val speakOnTapEnabled: Boolean = false,
    val voiceCommandEnabled: Boolean = false,
    // Module B — Hearing
    val visualAlertsEnabled: Boolean = false,
    val flashBlinkEnabled: Boolean = false,
    val vibrationPatternsEnabled: Boolean = false,
    val callVibrationPattern: VibrationPattern = VibrationPattern.LONG_PULSE,
    val messageVibrationPattern: VibrationPattern = VibrationPattern.DOUBLE_PULSE,
    val otherVibrationPattern: VibrationPattern = VibrationPattern.SHORT_PULSE,
    // Module C — Speech
    val quickPhraseShortcutEnabled: Boolean = false
)

/** Onboarding's multi-select options. "None, I'll customize manually" is the empty selection, not a member. */
enum class OnboardingCategory {
    LOW_VISION,
    HARD_OF_HEARING,
    SPEECH_DIFFICULTY
}

/**
 * A small named set rather than a free-form pattern editor — enough for calls, messages,
 * and other alerts to feel distinguishable by touch alone (Module B, Chidinma's persona),
 * without building a full custom-pattern composer for a coursework app.
 */
enum class VibrationPattern(val label: String, val shortLabel: String, val timings: LongArray) {
    SHORT_PULSE("Short pulse", "Short", longArrayOf(0, 120)),
    DOUBLE_PULSE("Double pulse", "Double", longArrayOf(0, 120, 100, 120)),
    LONG_PULSE("Long pulse", "Long", longArrayOf(0, 400)),
    SOS("SOS-style", "SOS", longArrayOf(0, 100, 100, 100, 100, 100, 200, 300, 100, 300, 100, 300, 200, 100, 100, 100, 100, 100))
}
