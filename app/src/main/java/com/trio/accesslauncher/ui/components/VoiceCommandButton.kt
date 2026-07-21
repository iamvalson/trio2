package com.trio.accesslauncher.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.trio.accesslauncher.ui.theme.minTouchTarget

/**
 * Mic button that owns its own RECORD_AUDIO permission flow. Per the coursework spec,
 * the in-app rationale must be shown *before* the system dialog, so the user knows why
 * before Android asks — and a denial gets a short explanation instead of the button
 * silently doing nothing.
 */
@Composable
fun VoiceCommandButton(onStartListening: () -> Unit) {
    val context = LocalContext.current
    var showRationale by remember { mutableStateOf(false) }
    var showDeniedMessage by remember { mutableStateOf(false) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) onStartListening() else showDeniedMessage = true }

    IconButton(
        onClick = {
            val hasPermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) onStartListening() else showRationale = true
        },
        modifier = Modifier.size(48.dp)
    ) {
        Icon(Icons.Filled.Mic, contentDescription = "Voice command: open an app by name")
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text("Microphone access") },
            text = {
                Text(
                    "Voice command needs the microphone to hear which app you'd like to open. " +
                        "Audio is only used while listening and isn't saved."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationale = false
                        requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.minTouchTarget()
                ) { Text("Continue") }
            },
            dismissButton = {
                TextButton(onClick = { showRationale = false }, modifier = Modifier.minTouchTarget()) { Text("Not now") }
            }
        )
    }

    if (showDeniedMessage) {
        AlertDialog(
            onDismissRequest = { showDeniedMessage = false },
            title = { Text("Microphone access needed") },
            text = {
                Text(
                    "Voice command can't listen without microphone access. You can allow it " +
                        "from Android Settings > Apps > AccessLauncher > Permissions."
                )
            },
            confirmButton = {
                TextButton(onClick = { showDeniedMessage = false }, modifier = Modifier.minTouchTarget()) { Text("OK") }
            }
        )
    }
}
