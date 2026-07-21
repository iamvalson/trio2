package com.trio.accesslauncher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.AppInfo
import com.trio.accesslauncher.ui.theme.LocalAccessibilityProfile
import com.trio.accesslauncher.ui.theme.scaledBy

/**
 * 48dp is the Material accessibility minimum touch target (Fitts's Law: below this,
 * hit-rate drops sharply for users with tremor or low fine-motor precision — one of
 * this app's target personas). This floor is intentionally never multiplied by the
 * UI-scale preference below, so the scale slider can only ever grow the tap target,
 * never shrink it under 48dp even at its smallest (85%) setting.
 */
private val MinTouchTarget = 48.dp
private val BaseIconSize = 56.dp

/**
 * Icon + label tile, never icon-only — low-vision users need the text label to confirm
 * identity. [isArmed] highlights the tile when speak-on-tap (Phase 3) has spoken its
 * name and is waiting for a confirming second tap.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(
    app: AppInfo,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
    isArmed: Boolean = false
) {
    val scale = LocalAccessibilityProfile.current.uiScale
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isArmed) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .combinedClickable(
                interactionSource = remember(app.id) { MutableInteractionSource() },
                indication = null,
                onClick = onTap,
                onLongClick = onLongPress
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            bitmap = app.icon,
            contentDescription = null,
            modifier = Modifier.size(BaseIconSize.scaledBy(scale))
        )
        Text(
            text = app.label,
            color = if (isArmed) MaterialTheme.colorScheme.onPrimaryContainer else Color.Unspecified,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = MaterialTheme.typography.labelLarge.fontSize.scaledBy(scale)
            ),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
