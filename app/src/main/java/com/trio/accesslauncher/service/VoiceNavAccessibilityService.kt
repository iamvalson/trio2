package com.trio.accesslauncher.service

import android.Manifest
import android.accessibilityservice.AccessibilityButtonController
import android.accessibilityservice.AccessibilityService
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import com.trio.accesslauncher.data.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * The system-wide counterpart to the home-screen voice command button (Module A):
 * once enabled here and assigned to Android's Accessibility Button (Settings ->
 * Accessibility), a tap works from *inside any app* — Phone, Camera, anything — not
 * just while AccessLauncher is in the foreground. This is the only non-root mechanism
 * that reaches into other apps' screens; the physical power button itself can't be
 * intercepted by a third-party app on Android for security reasons, so this is the
 * closest equivalent to a global "press a button, say where to go" shortcut.
 *
 * Deliberately does not read or narrate other apps' on-screen content (canRetrieveWindowContent
 * is false in the config) — that would be reinventing TalkBack. This only recognizes
 * "home"/"back"/"recents" as global navigation and otherwise tries to open an app by
 * spoken name, the same matching AppRepository.matchVoiceCommand already does for the
 * in-launcher voice button.
 */
class VoiceNavAccessibilityService : AccessibilityService() {

    private lateinit var appRepository: AppRepository
    private lateinit var ttsSpeaker: TtsSpeaker
    private lateinit var voiceCommandRecognizer: VoiceCommandRecognizer
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val accessibilityButtonCallback = object : AccessibilityButtonController.AccessibilityButtonCallback() {
        override fun onClicked(controller: AccessibilityButtonController) = onAccessibilityButtonClicked()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        appRepository = AppRepository(applicationContext)
        ttsSpeaker = TtsSpeaker(applicationContext)
        voiceCommandRecognizer = VoiceCommandRecognizer(applicationContext)
        accessibilityButtonController.registerAccessibilityButtonCallback(accessibilityButtonCallback)
    }

    private fun onAccessibilityButtonClicked() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ttsSpeaker.speak("Microphone permission is needed. Grant it from AccessLauncher settings first.")
            return
        }
        ttsSpeaker.speak("Listening")
        voiceCommandRecognizer.listenOnce(
            onResult = ::handleCommand,
            onFailure = { ttsSpeaker.speak("Sorry, I didn't catch that.") }
        )
    }

    private fun handleCommand(spokenText: String) {
        when {
            spokenText.contains("home", ignoreCase = true) -> {
                ttsSpeaker.speak("Going home")
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
            spokenText.contains("back", ignoreCase = true) -> {
                ttsSpeaker.speak("Going back")
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
            spokenText.contains("recent", ignoreCase = true) -> {
                ttsSpeaker.speak("Showing recent apps")
                performGlobalAction(GLOBAL_ACTION_RECENTS)
            }
            else -> openAppByVoice(spokenText)
        }
    }

    private fun openAppByVoice(spokenText: String) {
        serviceScope.launch {
            val apps = appRepository.loadAllApps()
            val match = AppRepository.matchVoiceCommand(spokenText, apps)
            if (match != null) {
                ttsSpeaker.speak("Opening ${match.label}")
                appRepository.launchApp(match.component)
            } else {
                ttsSpeaker.speak("No app found matching \"$spokenText\"")
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        accessibilityButtonController.unregisterAccessibilityButtonCallback(accessibilityButtonCallback)
        serviceScope.cancel()
        if (::ttsSpeaker.isInitialized) ttsSpeaker.shutdown()
        super.onDestroy()
    }
}
