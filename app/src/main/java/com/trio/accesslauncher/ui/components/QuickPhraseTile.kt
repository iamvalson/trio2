package com.trio.accesslauncher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.QuickPhrase
import com.trio.accesslauncher.ui.theme.LocalAccessibilityProfile
import com.trio.accesslauncher.ui.theme.scaledBy

private val MinTouchTarget = 48.dp

/** Tap speaks the phrase immediately (Module C's AAC board); long-press opens [QuickPhraseActionSheet]. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuickPhraseTile(
    phrase: QuickPhrase,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = LocalAccessibilityProfile.current.uiScale
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = MinTouchTarget * 2, minHeight = MinTouchTarget)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .combinedClickable(
                interactionSource = remember(phrase.id) { MutableInteractionSource() },
                indication = null,
                onClick = onTap,
                onLongClick = onLongPress
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = phrase.text,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = MaterialTheme.typography.titleMedium.fontSize.scaledBy(scale)
            ),
            textAlign = TextAlign.Center
        )
    }
}
