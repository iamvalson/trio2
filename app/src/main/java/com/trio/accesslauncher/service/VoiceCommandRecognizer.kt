package com.trio.accesslauncher.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * One-shot voice capture for "open camera"-style commands: creates a fresh
 * [SpeechRecognizer] per call and destroys it when done (Android's guidance is not to
 * hold one alive indefinitely) rather than keeping a long-lived listening session.
 * Caller is responsible for already holding RECORD_AUDIO before invoking [listenOnce].
 */
class VoiceCommandRecognizer(private val context: Context) {

    fun listenOnce(onResult: (String) -> Unit, onFailure: () -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onFailure()
            return
        }
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle) {
                val text = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                recognizer.destroy()
                if (text != null) onResult(text) else onFailure()
            }

            override fun onError(error: Int) {
                recognizer.destroy()
                onFailure()
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }
}
