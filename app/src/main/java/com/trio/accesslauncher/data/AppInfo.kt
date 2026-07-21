package com.trio.accesslauncher.data

import android.content.ComponentName
import androidx.compose.ui.graphics.ImageBitmap

/**
 * One launchable activity, as reported by LauncherApps. [id] (the flattened component
 * name) is what favorites and long-press actions key off — package name alone isn't
 * enough because a single app can expose more than one launchable activity.
 */
data class AppInfo(
    val component: ComponentName,
    val label: String,
    val icon: ImageBitmap,
    val isSystemApp: Boolean
) {
    val packageName: String get() = component.packageName
    val id: String get() = component.flattenToString()
}
