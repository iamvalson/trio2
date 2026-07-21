package com.trio.accesslauncher.ui.theme

import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.AccessibilityProfile

/**
 * Provided once at the app root (see AppRoot) so UI scale, contrast/theme mode, and
 * per-module flags reach every screen without threading a growing parameter list
 * through every composable — the same pattern Compose itself uses for cross-cutting
 * concerns like LocalContentColor.
 */
val LocalAccessibilityProfile = compositionLocalOf { AccessibilityProfile() }

/** Scales a size by the user's UI-scale preference. Never use this for touch-target floors. */
fun Dp.scaledBy(scale: Float): Dp = this * scale

fun TextUnit.scaledBy(scale: Float): TextUnit = this * scale

/**
 * Material3's Button/TextButton/OutlinedButton (40dp) and FilterChip (32dp) default
 * below the 48dp accessibility floor this app otherwise enforces everywhere (IconButton
 * and every custom tile already sit at 48dp) — apply this to every such call site.
 */
fun Modifier.minTouchTarget(): Modifier = this.heightIn(min = 48.dp)
