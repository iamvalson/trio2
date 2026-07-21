package com.trio.accesslauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

/**
 * Source of truth for "what apps exist on this device". Built on LauncherApps rather
 * than plain PackageManager because it's the API Android designed for launcher roles:
 * it already excludes non-launchable components, resolves per-profile (work profile)
 * users, and offers [LauncherApps.startMainActivity], the sanctioned way for a launcher
 * to open another app.
 */
class AppRepository(private val context: Context) {

    private val launcherApps: LauncherApps =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userHandle: UserHandle = Process.myUserHandle()

    suspend fun loadAllApps(): List<AppInfo> = withContext(Dispatchers.Default) {
        val densityDpi = context.resources.displayMetrics.densityDpi
        launcherApps.getActivityList(null, userHandle)
            .map { activityInfo ->
                val icon = activityInfo.getIcon(densityDpi).toBitmap().asImageBitmap()
                val isSystemApp = activityInfo.applicationInfo.flags and
                    ApplicationInfo.FLAG_SYSTEM != 0
                AppInfo(
                    component = activityInfo.componentName,
                    label = activityInfo.label.toString(),
                    icon = icon,
                    isSystemApp = isSystemApp
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    /** Emits whenever the installed-app set changes, so the caller knows to reload. */
    fun packageChanges(): Flow<Unit> = callbackFlow {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageAdded(packageName: String?, user: UserHandle?) { trySend(Unit) }
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) { trySend(Unit) }
            override fun onPackageChanged(packageName: String?, user: UserHandle?) { trySend(Unit) }
            override fun onPackagesAvailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean
            ) { trySend(Unit) }
            override fun onPackagesUnavailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean
            ) { trySend(Unit) }
        }
        launcherApps.registerCallback(callback)
        awaitClose { launcherApps.unregisterCallback(callback) }
    }

    fun launchApp(component: ComponentName, sourceBounds: Rect? = null) {
        launcherApps.startMainActivity(component, userHandle, sourceBounds, null)
    }

    fun appInfoIntent(packageName: String): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }

    fun uninstallIntent(packageName: String): Intent =
        Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
        }

    companion object {
        /**
         * Strips common lead-in phrases ("open "/"launch "/"start ") and returns the
         * first case-insensitive label match. Shared by the in-launcher voice command
         * (LauncherViewModel) and the system-wide accessibility-shortcut voice trigger
         * (VoiceNavAccessibilityService), which otherwise both need identical parsing.
         */
        fun matchVoiceCommand(spokenText: String, apps: List<AppInfo>): AppInfo? {
            val withoutLeadIn = spokenText.lowercase()
                .removePrefix("open ")
                .removePrefix("launch ")
                .removePrefix("start ")
                .trim()
            val query = withoutLeadIn.ifBlank { spokenText.lowercase() }
            return apps.firstOrNull { it.label.contains(query, ignoreCase = true) }
        }
    }
}
