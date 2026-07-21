package com.trio.accesslauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.trio.accesslauncher.data.AccessibilityProfile

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface
)

private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary
)

private val HighContrastColors = lightColorScheme(
    primary = HighContrastPrimary,
    onPrimary = HighContrastOnPrimary,
    secondary = HighContrastPrimary,
    onSecondary = HighContrastOnPrimary,
    background = HighContrastBackground,
    onBackground = HighContrastOnBackground,
    surface = HighContrastBackground,
    onSurface = HighContrastOnBackground
)

private val TrueBlackColors = darkColorScheme(
    primary = TrueBlackPrimary,
    onPrimary = TrueBlackOnPrimary,
    secondary = TrueBlackPrimary,
    onSecondary = TrueBlackOnPrimary,
    background = TrueBlackBackground,
    onBackground = TrueBlackOnBackground,
    surface = TrueBlackBackground,
    onSurface = TrueBlackOnBackground
)

private val ColorblindSafeColors = lightColorScheme(
    primary = ColorblindPrimary,
    onPrimary = ColorblindOnPrimary,
    secondary = ColorblindSecondary,
    onSecondary = ColorblindOnSecondary,
    background = ColorblindBackground,
    onBackground = ColorblindOnBackground,
    surface = ColorblindBackground,
    onSurface = ColorblindOnBackground
)

/**
 * These four modes aren't mutually exclusive in the settings model (each is its own
 * switch), but they represent different, sometimes conflicting color choices — this
 * app renders one at a time rather than trying to blend them. True black wins first
 * since it's the most specific/intentional choice (OLED power + glare), then high
 * contrast, then the colorblind-safe palette, then system light/dark.
 */
@Composable
fun AccessLauncherTheme(
    profile: AccessibilityProfile = AccessibilityProfile(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        profile.trueBlackThemeEnabled -> TrueBlackColors
        profile.highContrastEnabled -> HighContrastColors
        profile.colorblindPaletteEnabled -> ColorblindSafeColors
        isSystemInDarkTheme() -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
