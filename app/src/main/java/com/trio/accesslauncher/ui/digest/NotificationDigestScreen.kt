package com.trio.accesslauncher.ui.digest

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.AlertCategory
import com.trio.accesslauncher.data.DigestEntry
import java.text.DateFormat
import java.util.Date

@Composable
fun NotificationDigestScreen(
    entries: List<DigestEntry>,
    onBack: () -> Unit
) {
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
                    text = "Notification Digest",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (entries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No notifications recorded yet. They'll show up here as they " +
                            "arrive, in case a sound or vibration alert was missed.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(entries, key = { it.id }) { entry ->
                        DigestRow(entry)
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun DigestRow(entry: DigestEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = categoryIcon(entry.category),
            contentDescription = null,
            modifier = Modifier
                .size(32.dp)
                .padding(top = 4.dp)
        )
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(text = entry.appLabel, style = MaterialTheme.typography.titleMedium)
            if (entry.title.isNotBlank()) {
                Text(text = entry.title, style = MaterialTheme.typography.bodyLarge)
            }
            if (entry.text.isNotBlank()) {
                Text(text = entry.text, style = MaterialTheme.typography.bodyLarge)
            }
            Text(
                text = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(entry.timestampMillis)),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun categoryIcon(category: AlertCategory): ImageVector = when (category) {
    AlertCategory.CALL -> Icons.Filled.Call
    AlertCategory.MESSAGE -> Icons.AutoMirrored.Filled.Message
    AlertCategory.OTHER -> Icons.Filled.Info
}
