package com.trio.accesslauncher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.quickPhrasesDataStore by preferencesDataStore(name = "quick_phrases")

/** A single AAC board entry. Id is a random UUID, not list position, so edits/deletes never shift another phrase's identity. */
data class QuickPhrase(val id: String, val text: String)

private const val FIELD_SEPARATOR = ""
private const val RECORD_SEPARATOR = ""

private object QuickPhraseKeys {
    val PHRASES = stringPreferencesKey("phrases")
    val DEFAULTS_SEEDED = booleanPreferencesKey("defaults_seeded")
}

private val DefaultPhrases = listOf(
    "Yes", "No", "Thank you", "Please wait",
    "I need help", "I don't understand", "Can you repeat that?", "Excuse me"
)

private fun encode(phrases: List<QuickPhrase>): String =
    phrases.joinToString(RECORD_SEPARATOR) { "${it.id}$FIELD_SEPARATOR${it.text}" }

private fun decode(raw: String?): List<QuickPhrase> {
    if (raw.isNullOrEmpty()) return emptyList()
    return raw.split(RECORD_SEPARATOR).mapNotNull { record ->
        val parts = record.split(FIELD_SEPARATOR, limit = 2)
        if (parts.size == 2) QuickPhrase(id = parts[0], text = parts[1]) else null
    }
}

/**
 * AAC quick-phrase board storage (Module C). Stored as one delimited string rather than
 * stringSetPreferencesKey because board order matters and a Set has none, and a full
 * JSON dependency isn't justified for one small ordered list of short strings.
 */
class QuickPhraseRepository(private val context: Context) {

    val phrases: Flow<List<QuickPhrase>> =
        context.quickPhrasesDataStore.data.map { decode(it[QuickPhraseKeys.PHRASES]) }

    /** Seeds a starter set exactly once, tracked separately from list-emptiness so a user who deletes every phrase stays at zero. */
    suspend fun seedDefaultsIfNeeded() {
        context.quickPhrasesDataStore.edit { prefs ->
            if (prefs[QuickPhraseKeys.DEFAULTS_SEEDED] != true) {
                prefs[QuickPhraseKeys.PHRASES] = encode(
                    DefaultPhrases.map { QuickPhrase(id = UUID.randomUUID().toString(), text = it) }
                )
                prefs[QuickPhraseKeys.DEFAULTS_SEEDED] = true
            }
        }
    }

    suspend fun addPhrase(text: String) {
        if (text.isBlank()) return
        context.quickPhrasesDataStore.edit { prefs ->
            val current = decode(prefs[QuickPhraseKeys.PHRASES])
            prefs[QuickPhraseKeys.PHRASES] = encode(current + QuickPhrase(id = UUID.randomUUID().toString(), text = text.trim()))
        }
    }

    suspend fun updatePhrase(id: String, text: String) {
        if (text.isBlank()) return
        context.quickPhrasesDataStore.edit { prefs ->
            val current = decode(prefs[QuickPhraseKeys.PHRASES])
            prefs[QuickPhraseKeys.PHRASES] = encode(current.map { if (it.id == id) it.copy(text = text.trim()) else it })
        }
    }

    suspend fun deletePhrase(id: String) {
        context.quickPhrasesDataStore.edit { prefs ->
            val current = decode(prefs[QuickPhraseKeys.PHRASES])
            prefs[QuickPhraseKeys.PHRASES] = encode(current.filterNot { it.id == id })
        }
    }
}
