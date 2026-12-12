package com.example.system

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.PowerManager
import android.view.WindowManager

class WakeLockController(context: Context) {
  private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
  private var wakeLock: PowerManager.WakeLock? = null

  @SuppressLint("WakelockTimeout")
  fun setWakeLock(activity: Activity?, enabled: Boolean): Boolean {
    if (enabled) {
      activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      if (wakeLock == null) {
        wakeLock =
          powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG).apply {
            setReferenceCounted(false)
          }
      }
      if (wakeLock?.isHeld == false) {
        try {
          // Acquire with a 4-hour safety cap while foregrounded; renewed on toggle/resume
          wakeLock?.acquire(4 * 60 * 60 * 1000L)
        } catch (_: SecurityException) {
          return false
        }
      }
      return true
    } else {
      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      if (wakeLock?.isHeld == true) {
        try {
          wakeLock?.release()
        } catch (_: RuntimeException) {
          // Already released
        }
      }
      return false
    }
  }

  fun release() {
    if (wakeLock?.isHeld == true) {
      try {
        wakeLock?.release()
      } catch (_: RuntimeException) {
        // Ignore if already released
      }
    }
  }

  companion object {
    private const val WAKE_LOCK_TAG = "UltronControl:CommandCenterWakeLock"
  }
}
