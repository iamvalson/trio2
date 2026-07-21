package com.trio.accesslauncher.service

import android.content.Context
import android.speech.tts.TextToSpeech

/**
 * Thin wrapper around [TextToSpeech]: init is async and callback-based, so callers just
 * call [speak] and it's a no-op until the engine reports ready (silently dropping any
 * speech requested in that brief window rather than queuing it, since a stale queued
 * utterance from an app the user has since moved past would be confusing, not helpful).
 */
class TtsSpeaker(context: Context) {
    private var isReady = false
    private val engine: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        isReady = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String) {
        if (!isReady) return
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utterance")
    }

    fun shutdown() {
        engine.stop()
        engine.shutdown()
    }
}
