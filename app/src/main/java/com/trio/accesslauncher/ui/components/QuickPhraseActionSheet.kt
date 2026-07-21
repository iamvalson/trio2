package com.trio.accesslauncher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.QuickPhrase

/** Long-press action sheet for one AAC board entry: speak, send as a text message, edit, delete. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickPhraseActionSheet(
    phrase: QuickPhrase,
    onDismiss: () -> Unit,
    onSpeak: () -> Unit,
    onSendMessage: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Text(
            text = phrase.text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        QuickPhraseActionRow(Icons.Filled.RecordVoiceOver, "Speak", onSpeak)
        QuickPhraseActionRow(Icons.AutoMirrored.Filled.Send, "Send as message", onSendMessage)
        QuickPhraseActionRow(Icons.Filled.Edit, "Edit", onEdit)
        QuickPhraseActionRow(Icons.Filled.Delete, "Delete", onDelete)
    }
}

@Composable
private fun QuickPhraseActionRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(label, style = MaterialTheme.typography.bodyLarge) },
        leadingContent = { Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp)) },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}
