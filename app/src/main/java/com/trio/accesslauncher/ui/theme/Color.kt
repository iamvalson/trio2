package com.trio.accesslauncher.ui.theme

import androidx.compose.ui.graphics.Color

// Default Material 3 palette (system light/dark).
val Primary = Color(0xFF1B5E20)
val OnPrimary = Color(0xFFFFFFFF)
val Secondary = Color(0xFF33691E)
val OnSecondary = Color(0xFFFFFFFF)
val Background = Color(0xFFFDFDF6)
val OnBackground = Color(0xFF1A1C18)
val Surface = Color(0xFFFDFDF6)
val OnSurface = Color(0xFF1A1C18)

// High-contrast: pure black-on-white maximizes the WCAG contrast ratio (21:1, far above
// the 4.5:1 AA minimum audited in Phase 6) for users like Ade who struggle with the
// subtler default palette.
val HighContrastPrimary = Color(0xFF000000)
val HighContrastOnPrimary = Color(0xFFFFFFFF)
val HighContrastBackground = Color(0xFFFFFFFF)
val HighContrastOnBackground = Color(0xFF000000)

// True black: pure #000000 (not Material's usual #121212 dark surface) — the spec asks
// for this specifically for OLED power saving and glare reduction, distinct from the
// system dark theme.
val TrueBlackBackground = Color(0xFF000000)
val TrueBlackOnBackground = Color(0xFFFFFFFF)
val TrueBlackPrimary = Color(0xFF8AB4F8)
val TrueBlackOnPrimary = Color(0xFF000000)

// Deuteranopia-safe accents (Okabe-Ito palette): blue/orange read as distinct to
// red-green colorblind users where a red/green pair would not.
val ColorblindPrimary = Color(0xFF0072B2) // blue
val ColorblindOnPrimary = Color(0xFFFFFFFF)
val ColorblindSecondary = Color(0xFFE69F00) // orange
val ColorblindOnSecondary = Color(0xFF000000)
val ColorblindBackground = Color(0xFFFDFDF6)
val ColorblindOnBackground = Color(0xFF1A1C18)
