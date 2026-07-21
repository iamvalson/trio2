package com.trio.accesslauncher.viewmodel

import androidx.lifecycle.ViewModel
import com.trio.accesslauncher.data.DigestEntry
import com.trio.accesslauncher.data.NotificationDigestRepository
import kotlinx.coroutines.flow.StateFlow

/** Thin pass-through to [NotificationDigestRepository]; kept as a ViewModel for consistency with the rest of the app's MVVM layering, even though there's no extra logic yet. */
class NotificationDigestViewModel : ViewModel() {
    val entries: StateFlow<List<DigestEntry>> = NotificationDigestRepository.entries
}
