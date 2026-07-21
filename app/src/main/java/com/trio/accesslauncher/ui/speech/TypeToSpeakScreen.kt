package com.trio.accesslauncher.ui.speech

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.ui.theme.minTouchTarget

/**
 * Free-form speech output for anything not already saved as a quick phrase (Module C,
 * Tunde's persona): type, tap Speak, and the sentence reads aloud through TTS
 * immediately — no separate "send" step, since this stands in for the user's own voice
 * in the moment, not a message to compose and dispatch later. A typed sentence worth
 * reusing can be saved onto the AAC board without retyping it.
 *
 * Deliberately out of scope: real-time call transcription/RTT. This screen only speaks
 * what the user types; it does not listen to or caption an ongoing phone call.
 */
@Composable
fun TypeToSpeakScreen(
    onSpeak: (String) -> Unit,
    onSaveAsPhrase: (String) -> Unit,
    onBack: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Type to Speak",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 16.dp),
                textStyle = MaterialTheme.typography.headlineSmall,
                placeholder = { Text("Type what you want to say...") }
            )

            Button(
                onClick = { onSpeak(text) },
                enabled = text.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .minTouchTarget()
            ) {
                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null)
                Text(text = "Speak", modifier = Modifier.padding(start = 8.dp))
            }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                OutlinedButton(
                    onClick = { text = "" },
                    enabled = text.isNotBlank(),
                    modifier = Modifier.weight(1f).minTouchTarget()
                ) {
                    Icon(Icons.Filled.Clear, contentDescription = null)
                    Text(text = "Clear", modifier = Modifier.padding(start = 8.dp))
                }
                OutlinedButton(
                    onClick = { onSaveAsPhrase(text); text = "" },
                    enabled = text.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                        .minTouchTarget()
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Text(text = "Save", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}
