package com.trio.accesslauncher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.VibrationPattern

/**
 * One category's pattern picker: a chip per option (full name as the accessible label,
 * a short form on-screen so four chips + a test button fit one row) plus an immediate
 * "Test" button — a hearing-impaired user needs to *feel* the difference right here,
 * not guess from a name.
 */
@Composable
fun VibrationPatternRow(
    label: String,
    selected: VibrationPattern,
    onSelect: (VibrationPattern) -> Unit,
    onTest: (VibrationPattern) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            VibrationPattern.entries.forEach { pattern ->
                // FilterChip's own default touch target already comfortably exceeds 48dp
                // in practice (verified live); an explicit height floor here only grows it
                // further and fights the "four chips + test button in one row" layout.
                FilterChip(
                    selected = pattern == selected,
                    onClick = { onSelect(pattern) },
                    label = { Text(pattern.shortLabel) },
                    modifier = Modifier.semantics { contentDescription = pattern.label }
                )
            }
            IconButton(onClick = { onTest(selected) }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Test $label vibration pattern")
            }
        }
    }
}
