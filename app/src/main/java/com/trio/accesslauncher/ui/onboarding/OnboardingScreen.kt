package com.trio.accesslauncher.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.unit.dp
import com.trio.accesslauncher.data.OnboardingCategory
import com.trio.accesslauncher.ui.theme.minTouchTarget

private data class OnboardingOption(
    val category: OnboardingCategory?, // null represents "None, I'll customize manually"
    val title: String,
    val description: String
)

private val options = listOf(
    OnboardingOption(
        OnboardingCategory.LOW_VISION,
        "Low vision",
        "Larger text and icons, a simplified layout, and app names spoken aloud on tap."
    ),
    OnboardingOption(
        OnboardingCategory.HARD_OF_HEARING,
        "Hard of hearing",
        "Visual alerts and distinct vibration patterns for calls and messages."
    ),
    OnboardingOption(
        OnboardingCategory.SPEECH_DIFFICULTY,
        "Speech difficulty",
        "Quick phrases spoken aloud for you, available right from the home screen."
    ),
    OnboardingOption(
        category = null,
        title = "None, I'll customize manually",
        description = "Skip these defaults — every setting is still available afterward."
    )
)

/**
 * First-run setup: a single multi-select screen, not a multi-page wizard, matching
 * the spec's "multi-select screen" — a wizard-style flow would add navigation
 * complexity this coursework app doesn't need for one question.
 */
@Composable
fun OnboardingScreen(onComplete: (Set<OnboardingCategory>) -> Unit) {
    var selected by remember { mutableStateOf(setOf<OnboardingCategory>()) }
    var noneSelected by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "Let's set up your phone", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Which of these would you like your phone customized for? " +
                        "You can pick more than one, and change anything later in Settings.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                options.forEach { option ->
                    val checked = if (option.category == null) noneSelected else option.category in selected
                    OnboardingOptionCard(
                        title = option.title,
                        description = option.description,
                        checked = checked,
                        onToggle = {
                            if (option.category == null) {
                                noneSelected = true
                                selected = emptySet()
                            } else {
                                noneSelected = false
                                selected = if (option.category in selected) {
                                    selected - option.category
                                } else {
                                    selected + option.category
                                }
                            }
                        }
                    )
                }
            }

            Button(
                onClick = { onComplete(selected) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .minTouchTarget()
            ) {
                Text("Get Started")
            }
        }
    }
}

@Composable
private fun OnboardingOptionCard(
    title: String,
    description: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Card(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        colors = if (checked) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.padding(start = 8.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
