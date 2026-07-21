package com.trio.accesslauncher.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.trio.accesslauncher.data.AlertCategory
import com.trio.accesslauncher.data.DigestEntry
import com.trio.accesslauncher.data.NotificationDigestRepository
import com.trio.accesslauncher.data.SettingsRepository
import com.trio.accesslauncher.ui.alert.VisualAlertActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Requires BIND_NOTIFICATION_LISTENER_SERVICE — a special permission the user must
 * grant manually via Settings > Notification access (there is no runtime request
 * dialog for it; see the "Notification access" row in SettingsScreen for the in-app
 * rationale + link to that system screen).
 */
class AccessNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var vibrationPlayer: VibrationPlayer
    private lateinit var flashBlinker: FlashBlinker

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(applicationContext)
        vibrationPlayer = VibrationPlayer(applicationContext)
        flashBlinker = FlashBlinker(applicationContext)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Ignore our own visual-alert notification, otherwise it would retrigger itself.
        if (sbn.packageName == applicationContext.packageName) return
        // Ongoing/foreground-service notifications (music players, "app is running") aren't new alerts.
        if (sbn.isOngoing) return

        val appLabel = runCatching {
            val pm = applicationContext.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
        }.getOrDefault(sbn.packageName)
        val title = sbn.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = sbn.notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val category = classify(sbn.notification)

        serviceScope.launch {
            val profile = settingsRepository.profile.first()

            NotificationDigestRepository.record(
                DigestEntry(
                    appLabel = appLabel,
                    title = title,
                    text = text,
                    category = category,
                    timestampMillis = sbn.postTime
                )
            )

            if (profile.vibrationPatternsEnabled) {
                val pattern = when (category) {
                    AlertCategory.CALL -> profile.callVibrationPattern
                    AlertCategory.MESSAGE -> profile.messageVibrationPattern
                    AlertCategory.OTHER -> profile.otherVibrationPattern
                }
                vibrationPlayer.play(pattern)
            }

            if (profile.flashBlinkEnabled) {
                flashBlinker.blink()
            }

            if (profile.visualAlertsEnabled) {
                showVisualAlert(appLabel, title, text)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun classify(notification: Notification): AlertCategory = when (notification.category) {
        Notification.CATEGORY_CALL -> AlertCategory.CALL
        Notification.CATEGORY_MESSAGE -> AlertCategory.MESSAGE
        else -> AlertCategory.OTHER
    }

    /**
     * Full-screen intent notification: the standard Android mechanism for urgent,
     * interruptive alerts (the same one dialers/alarms use). It shows truly full-screen
     * over the lock screen, or as a high-visibility heads-up banner if the device is
     * already unlocked and in use — either way, a strong visual cue, which is the point
     * for a user who might miss a quieter notification (Module B, Chidinma's persona).
     */
    private fun showVisualAlert(appLabel: String, title: String, text: String) {
        val fullScreenIntent = Intent(applicationContext, VisualAlertActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(VisualAlertActivity.EXTRA_APP_LABEL, appLabel)
            putExtra(VisualAlertActivity.EXTRA_TITLE, title)
            putExtra(VisualAlertActivity.EXTRA_TEXT, text)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = ensureChannel()
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("$appLabel: $title")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(VISUAL_ALERT_NOTIFICATION_ID, notification)
    }

    private fun ensureChannel(): String {
        val channelId = "visual_alert_channel"
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(channelId) == null) {
            val channel = NotificationChannel(
                channelId,
                "Accessibility visual alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen alerts for incoming calls/messages (Module B)"
            }
            manager.createNotificationChannel(channel)
        }
        return channelId
    }

    companion object {
        private const val VISUAL_ALERT_NOTIFICATION_ID = 9001
    }
}
