package com.trio.accesslauncher.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.trio.accesslauncher.data.QuickPhrase
import com.trio.accesslauncher.data.QuickPhraseRepository
import com.trio.accesslauncher.service.TtsSpeaker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Backs both the Quick Phrase board and the Type-to-Speak screen (Module C) — both
 * speak through the same TTS engine and read/write the same saved-phrase list, so one
 * ViewModel avoids a second TextToSpeech instance and a second DataStore subscription.
 */
class QuickPhraseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QuickPhraseRepository(application)
    private val ttsSpeaker = TtsSpeaker(application)

    val phrases: StateFlow<List<QuickPhrase>> = repository.phrases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch { repository.seedDefaultsIfNeeded() }
    }

    override fun onCleared() {
        ttsSpeaker.shutdown()
        super.onCleared()
    }

    fun speak(text: String) = ttsSpeaker.speak(text)

    fun addPhrase(text: String) {
        viewModelScope.launch { repository.addPhrase(text) }
    }

    fun updatePhrase(id: String, text: String) {
        viewModelScope.launch { repository.updatePhrase(id, text) }
    }

    fun deletePhrase(id: String) {
        viewModelScope.launch { repository.deletePhrase(id) }
    }

    /**
     * Opens the default SMS app's compose screen prefilled with [text] via the standard
     * smsto: intent — no SEND_SMS/contacts permission needed since the user picks the
     * recipient and taps send themselves inside that app.
     */
    fun messageIntent(text: String): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).putExtra("sms_body", text)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                QuickPhraseViewModel(application)
            }
        }
    }
}
