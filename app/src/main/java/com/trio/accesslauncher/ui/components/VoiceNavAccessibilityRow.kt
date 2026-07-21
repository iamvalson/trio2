package com.trio.accesslauncher.ui.components

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.trio.accesslauncher.service.VoiceNavAccessibilityService
import com.trio.accesslauncher.ui.theme.minTouchTarget

private fun isVoiceNavServiceEnabled(context: Context): Boolean {
    val expected = ComponentName(context, VoiceNavAccessibilityService::class.java)
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    val splitter = TextUtils.SimpleStringSplitter(':')
    splitter.setString(enabledServices)
    while (splitter.hasNext()) {
        if (ComponentName.unflattenFromString(splitter.next()) == expected) return true
    }
    return false
}

/**
 * BIND_ACCESSIBILITY_SERVICE, like notification access, has no runtime dialog — only
 * the system's Accessibility settings screen can grant it, and the user must then also
 * assign it to the Accessibility Button themselves (no API lets us do that step for
 * them). This row explains both steps up front, since granting the permission alone
 * isn't enough to make the shortcut actually reachable.
 */
@Composable
fun VoiceNavAccessibilityRow() {
    val context = LocalContext.current
    var showRationale by remember { mutableStateOf(false) }
    var isEnabled by remember { mutableStateOf(isVoiceNavServiceEnabled(context)) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCheck = rememberUpdatedState { isVoiceNavServiceEnabled(context) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) isEnabled = currentCheck.value()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "System-wide voice navigation", style = MaterialTheme.typography.bodyLarge)
            Text(
                text = if (isEnabled) {
                    "Enabled — say \"home\", \"back\", or an app's name from any app via the Accessibility Button"
                } else {
                    "Not enabled yet"
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (!isEnabled) {
            Button(onClick = { showRationale = true }, modifier = Modifier.minTouchTarget()) { Text("Set up") }
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text("System-wide voice navigation") },
            text = {
                Text(
                    "This lets you say \"home\", \"back\", or an app's name from inside " +
                        "any app — not just AccessLauncher — using Android's Accessibility " +
                        "Button. Android will open its own Accessibility settings screen next: " +
                        "find AccessLauncher in the list, turn it on, then confirm you want it " +
                        "assigned to the Accessibility Button when asked. While you're there, " +
                        "TalkBack and Magnification on that same screen can help with other " +
                        "apps too, like Phone or Camera."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationale = false
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                    modifier = Modifier.minTouchTarget()
                ) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }, modifier = Modifier.minTouchTarget()) { Text("Not now") }
            }
        )
    }
}
