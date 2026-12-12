package com.example.data

import android.content.Context
import android.os.Build
import java.util.UUID

class UltronPreferences(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun getServerUrl(): String = prefs.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL

  fun saveServerUrl(url: String) {
    prefs.edit().putString(KEY_SERVER_URL, url).apply()
  }

  fun getSavedOneTimeKey(): String = prefs.getString(KEY_ONE_TIME_KEY, DEFAULT_KEY) ?: DEFAULT_KEY

  fun saveOneTimeKey(key: String) {
    if (key.isNotBlank()) {
      prefs.edit().putString(KEY_ONE_TIME_KEY, key).apply()
    }
  }

  fun getDeviceName(): String {
    val saved = prefs.getString(KEY_DEVICE_NAME, null)
    if (!saved.isNullOrBlank()) return saved
    val detected = detectDefaultDeviceName()
    prefs.edit().putString(KEY_DEVICE_NAME, detected).apply()
    return detected
  }

  fun saveDeviceName(name: String) {
    val clean = name.trim().ifBlank { DEFAULT_DEVICE_NAME }
    prefs.edit().putString(KEY_DEVICE_NAME, clean).apply()
  }

  fun getOrCreateDeviceId(): String {
    val existing = prefs.getString(KEY_DEVICE_ID, null)
    if (!existing.isNullOrBlank()) return existing
    val raw = UUID.randomUUID().toString().replace("-", "")
    val generated = "ultron-android-${raw.substring(0, 8)}-${raw.substring(8, 11)}"
    prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
    return generated
  }

  fun getLastSessionTimestamp(): Long = prefs.getLong(KEY_LAST_SESSION_TS, 0L)

  fun saveSessionTimestamp(timestampMillis: Long) {
    prefs.edit().putLong(KEY_LAST_SESSION_TS, timestampMillis).apply()
  }

  fun isWakeLockEnabled(): Boolean = prefs.getBoolean(KEY_WAKELOCK_ENABLED, true)

  fun setWakeLockEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_WAKELOCK_ENABLED, enabled).apply()
  }

  private fun detectDefaultDeviceName(): String {
    val manufacturer = Build.MANUFACTURER.orEmpty().trim()
    val model = Build.MODEL.orEmpty().trim()
    val lowerModel = model.lowercase()
    val isEmulator =
      lowerModel.contains("sdk") ||
        lowerModel.contains("emulator") ||
        lowerModel.contains("generic") ||
        manufacturer.equals("unknown", ignoreCase = true)

    if (isEmulator || model.isBlank()) {
      return DEFAULT_DEVICE_NAME
    }
    val formattedManufacturer =
      manufacturer.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    return if (model.startsWith(manufacturer, ignoreCase = true)) {
      model
    } else {
      "$formattedManufacturer $model".trim()
    }
  }

  companion object {
    private const val PREFS_NAME = "ultron_control_prefs"
    private const val KEY_SERVER_URL = "active_server_url"
    private const val KEY_ONE_TIME_KEY = "last_one_time_key"
    private const val KEY_DEVICE_NAME = "authorized_device_name"
    private const val KEY_DEVICE_ID = "persistent_device_id"
    private const val KEY_LAST_SESSION_TS = "last_session_timestamp"
    private const val KEY_WAKELOCK_ENABLED = "wakelock_enabled"

    const val DEFAULT_KEY = "QGJ8QUUU"
    const val DEFAULT_HOST_IP = "10.141.154.211:8000"
    const val LOCALHOST_HOST = "127.0.0.1:8000"
    const val DEFAULT_SERVER_URL = "http://$DEFAULT_HOST_IP/auto-login?key=$DEFAULT_KEY"
    const val DEFAULT_DEVICE_NAME = "Samsung SM-A346E"
  }
}
