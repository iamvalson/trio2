package com.trio.accesslauncher.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

enum class AlertCategory { CALL, MESSAGE, OTHER }

data class DigestEntry(
    val id: String = UUID.randomUUID().toString(),
    val appLabel: String,
    val title: String,
    val text: String,
    val category: AlertCategory,
    val timestampMillis: Long
)

/**
 * In-memory only, on purpose: this is a "recent notifications" digest (Module B), not a
 * permanent notification archive. It resets if the launcher process dies, which is an
 * acceptable, documented tradeoff for a coursework app — the alternative (Room or a
 * serialized DataStore list) is real work for a screen whose whole point is *recent*
 * activity, not lasting history. A plain singleton (not a ViewModel) because
 * NotificationListenerService and the Compose UI are different components that both
 * need the same live stream without one owning the other's lifecycle.
 */
object NotificationDigestRepository {
    private const val MAX_ENTRIES = 30

    private val _entries = MutableStateFlow<List<DigestEntry>>(emptyList())
    val entries: StateFlow<List<DigestEntry>> = _entries

    fun record(entry: DigestEntry) {
        _entries.update { current -> (listOf(entry) + current).take(MAX_ENTRIES) }
    }
}
