package com.trio.accesslauncher.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.AppInfo
import com.trio.accesslauncher.ui.components.AppListRow
import com.trio.accesslauncher.ui.components.AppTile
import com.trio.accesslauncher.ui.components.VoiceCommandButton
import com.trio.accesslauncher.ui.theme.LocalAccessibilityProfile
import com.trio.accesslauncher.ui.theme.minTouchTarget

@Composable
fun HomeScreen(
    favoriteApps: List<AppInfo>,
    armedForSpeakId: String?,
    onAppTap: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuickPhrases: () -> Unit,
    onStartVoiceCommand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = LocalAccessibilityProfile.current

    Surface(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (profile.voiceCommandEnabled) {
                    VoiceCommandButton(onStartListening = onStartVoiceCommand)
                }
                if (profile.quickPhraseShortcutEnabled) {
                    IconButton(onClick = onOpenQuickPhrases, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.RecordVoiceOver, contentDescription = "Quick phrases")
                    }
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Settings, contentDescription = "Accessibility settings")
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                if (favoriteApps.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No favorites yet",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Open All Apps below and long-press an app to add it here.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                } else if (profile.simplifiedLayoutEnabled) {
                    // Vertical list instead of a grid: fewer items visible per screen, but a
                    // single scan direction is easier to follow for users who struggle with
                    // two-dimensional visual scanning (Module A, Ade's persona).
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(favoriteApps, key = { it.id }) { app ->
                            AppListRow(
                                app = app,
                                isArmed = app.id == armedForSpeakId,
                                onTap = { onAppTap(app) },
                                onLongPress = { onAppLongPress(app) }
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 96.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        gridItems(favoriteApps, key = { it.id }) { app ->
                            AppTile(
                                app = app,
                                isArmed = app.id == armedForSpeakId,
                                onTap = { onAppTap(app) },
                                onLongPress = { onAppLongPress(app) }
                            )
                        }
                    }
                }
            }

            // Explicit, always-visible affordance rather than a swipe-up gesture: gestures
            // are easy to miss or mis-perform for users with limited fine motor control or
            // low vision, whereas a large labeled button is discoverable and predictable.
            Button(
                onClick = onOpenDrawer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .minTouchTarget()
            ) {
                Icon(Icons.Filled.Apps, contentDescription = null)
                Text(text = "All Apps", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
