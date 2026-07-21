package com.trio.accesslauncher.ui.alert

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.service.TtsSpeaker
import com.trio.accesslauncher.ui.theme.AccessLauncherTheme
import com.trio.accesslauncher.ui.theme.minTouchTarget

/**
 * Target of the full-screen intent posted by AccessNotificationListenerService. A
 * dedicated Activity — not part of MainActivity's screen-switcher — because a
 * full-screen intent needs its own launchable target, and this one must show over the
 * lock screen (showWhenLocked/turnScreenOn, set both in the manifest and here, since
 * only the runtime call is honored on some OEM builds).
 */
class VisualAlertActivity : ComponentActivity() {
    private var ttsSpeaker: TtsSpeaker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        val appLabel = intent.getStringExtra(EXTRA_APP_LABEL).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()

        val speaker = TtsSpeaker(applicationContext).also { ttsSpeaker = it }
        speaker.speak(listOf(appLabel, title, text).filter { it.isNotBlank() }.joinToString(". "))

        setContent {
            AccessLauncherTheme {
                VisualAlertScreen(
                    appLabel = appLabel,
                    title = title,
                    text = text,
                    onDismiss = { finish() }
                )
            }
        }
    }

    override fun onDestroy() {
        ttsSpeaker?.shutdown()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_APP_LABEL = "extra_app_label"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_TEXT = "extra_text"
    }
}

@Composable
private fun VisualAlertScreen(
    appLabel: String,
    title: String,
    text: String,
    onDismiss: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.errorContainer) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = appLabel, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            if (text.isNotBlank()) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .padding(top = 32.dp)
                    .fillMaxWidth()
                    .minTouchTarget()
            ) {
                Text("Dismiss")
            }
        }
    }
}
