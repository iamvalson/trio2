package com.trio.accesslauncher.ui.speech

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.QuickPhrase
import com.trio.accesslauncher.ui.components.QuickPhraseActionSheet
import com.trio.accesslauncher.ui.components.QuickPhraseEditDialog
import com.trio.accesslauncher.ui.components.QuickPhraseTile
import com.trio.accesslauncher.ui.theme.minTouchTarget

/**
 * Module C's AAC board (Tunde's persona): tap a saved phrase to speak it aloud through
 * TTS, or long-press for Speak/Send-as-message/Edit/Delete. "Type to Speak" is reached
 * from here rather than a separate top-level destination, keeping this screen the one
 * hub for every speech-output action.
 */
@Composable
fun QuickPhraseBoardScreen(
    phrases: List<QuickPhrase>,
    onSpeak: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onAdd: (String) -> Unit,
    onEdit: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onOpenTypeToSpeak: () -> Unit,
    onBack: () -> Unit
) {
    var actionTarget by remember { mutableStateOf<QuickPhrase?>(null) }
    var editTarget by remember { mutableStateOf<QuickPhrase?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Quick Phrases",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (phrases.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No quick phrases yet. Tap \"Add Phrase\" below to create one.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(phrases, key = { it.id }) { phrase ->
                        QuickPhraseTile(
                            phrase = phrase,
                            onTap = { onSpeak(phrase.text) },
                            onLongPress = { actionTarget = phrase }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.weight(1f).minTouchTarget()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text(text = "Add Phrase", modifier = Modifier.padding(start = 8.dp))
                }
                Button(onClick = onOpenTypeToSpeak, modifier = Modifier.weight(1f).minTouchTarget()) {
                    Icon(Icons.Filled.Keyboard, contentDescription = null)
                    Text(text = "Type to Speak", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }

    actionTarget?.let { phrase ->
        QuickPhraseActionSheet(
            phrase = phrase,
            onDismiss = { actionTarget = null },
            onSpeak = { onSpeak(phrase.text); actionTarget = null },
            onSendMessage = { onSendMessage(phrase.text); actionTarget = null },
            onEdit = { editTarget = phrase; actionTarget = null },
            onDelete = { onDelete(phrase.id); actionTarget = null }
        )
    }

    if (showAddDialog) {
        QuickPhraseEditDialog(
            initialText = "",
            title = "Add phrase",
            onDismiss = { showAddDialog = false },
            onConfirm = { text -> onAdd(text); showAddDialog = false }
        )
    }

    editTarget?.let { phrase ->
        QuickPhraseEditDialog(
            initialText = phrase.text,
            title = "Edit phrase",
            onDismiss = { editTarget = null },
            onConfirm = { text -> onEdit(phrase.id, text); editTarget = null }
        )
    }
}
