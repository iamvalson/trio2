package com.trio.accesslauncher.ui.components

import android.content.Intent
import android.provider.Settings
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
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.trio.accesslauncher.ui.theme.minTouchTarget

/**
 * BIND_NOTIFICATION_LISTENER_SERVICE has no runtime request dialog — the only way to
 * grant it is the system's "Notification access" screen, which this jumps to after
 * showing an in-app rationale first (same principle as the dangerous-permission flows,
 * applied to a special permission instead).
 */
@Composable
fun NotificationAccessRow() {
    val context = LocalContext.current
    var showRationale by remember { mutableStateOf(false) }

    fun checkGranted() = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

    var isGranted by remember { mutableStateOf(checkGranted()) }

    // Re-check on resume: the user grants this from a separate system Settings screen,
    // not a callback we get told about directly, so returning to this screen is the signal.
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentCheck = rememberUpdatedState(::checkGranted)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) isGranted = currentCheck.value()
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
            Text(text = "Notification access", style = MaterialTheme.typography.bodyLarge)
            Text(
                text = if (isGranted) "Granted — visual alerts and the digest can see notifications" else "Not granted yet",
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (!isGranted) {
            Button(onClick = { showRationale = true }, modifier = Modifier.minTouchTarget()) { Text("Grant") }
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text("Notification access") },
            text = {
                Text(
                    "Visual alerts, vibration patterns, and the notification digest all need " +
                        "to see incoming notifications. Android requires this to be turned on " +
                        "from its own Notification access settings screen, which will open next."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationale = false
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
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
