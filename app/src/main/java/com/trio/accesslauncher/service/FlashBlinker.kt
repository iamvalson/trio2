package com.trio.accesslauncher.service

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import kotlinx.coroutines.delay

/**
 * Blinks the torch via [CameraManager.setTorchMode] — the flashlight-toggle API, distinct
 * from opening a capture session, which is why this does *not* need the CAMERA permission
 * (only apps that actually capture images/video do). Silently no-ops on hardware without a
 * flash unit (common on emulators), which is an expected, non-fatal limitation to mention
 * in the demo rather than a bug.
 */
class FlashBlinker(context: Context) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val flashCameraId: String? = cameraManager.cameraIdList.firstOrNull { id ->
        cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    }

    suspend fun blink(times: Int = 3, onMs: Long = 300, offMs: Long = 300) {
        val id = flashCameraId ?: return
        repeat(times) {
            runCatching { cameraManager.setTorchMode(id, true) }
            delay(onMs)
            runCatching { cameraManager.setTorchMode(id, false) }
            delay(offMs)
        }
    }
}
