package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UltronPreferences
import com.example.network.ServerDiagnosticsProbe
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ActivePreset {
  LOCALHOST,
  HOTSPOT,
  CUSTOM,
}

data class LatencySample(
  val timestampMs: Long,
  val latencyMs: Int?,
  val isOnline: Boolean,
)

sealed interface UltronDestination {
  data object ConnectionStudio : UltronDestination

  data class LiveDashboard(val targetUrl: String, val isBaseRoot: Boolean) : UltronDestination
}

data class UltronUiState(
  val serverUrl: String = UltronPreferences.DEFAULT_SERVER_URL,
  val savedKey: String = UltronPreferences.DEFAULT_KEY,
  val activePreset: ActivePreset = ActivePreset.HOTSPOT,
  val isCustomAssemblerOpen: Boolean = false,
  val customHostInput: String = UltronPreferences.DEFAULT_HOST_IP,
  val customKeyInput: String = UltronPreferences.DEFAULT_KEY,
  val isOnline: Boolean = false,
  val isProbing: Boolean = true,
  val latestLatencyMs: Int? = null,
  val latencyHistory: List<LatencySample> = emptyList(),
  val activePort: String = "8000",
  val isWakeLockAcquired: Boolean = true,
  val isSessionAuthenticated: Boolean = false,
  val lastSessionTimestamp: Long = 0L,
  val deviceName: String = UltronPreferences.DEFAULT_DEVICE_NAME,
  val deviceId: String = "",
  val urlValidationError: String? = null,
  val destination: UltronDestination = UltronDestination.ConnectionStudio,
) {
  val connectedClientsCount: Int
    get() = if (isOnline || destination is UltronDestination.LiveDashboard) 1 else 0

  val formattedSessionTime: String?
    get() {
      if (lastSessionTimestamp <= 0L) return null
      val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
      return formatter.format(Date(lastSessionTimestamp))
    }
}

class UltronViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = UltronPreferences(application)

  private val _uiState = MutableStateFlow(loadInitialState())
  val uiState: StateFlow<UltronUiState> = _uiState.asStateFlow()

  init {
    startLiveTelemetryLoop()
  }

  private fun loadInitialState(): UltronUiState {
    val savedUrl = prefs.getServerUrl()
    val savedKey = ServerDiagnosticsProbe.extractKey(savedUrl) ?: prefs.getSavedOneTimeKey()
    val lastSessionTs = prefs.getLastSessionTimestamp()

    return UltronUiState(
      serverUrl = savedUrl,
      savedKey = savedKey,
      activePreset = detectPreset(savedUrl),
      customHostInput = ServerDiagnosticsProbe.extractHostAndPort(savedUrl).ifBlank {
        UltronPreferences.DEFAULT_HOST_IP
      },
      customKeyInput = savedKey,
      activePort = ServerDiagnosticsProbe.extractPort(savedUrl),
      isWakeLockAcquired = prefs.isWakeLockEnabled(),
      isSessionAuthenticated = lastSessionTs > 0L,
      lastSessionTimestamp = lastSessionTs,
      deviceName = prefs.getDeviceName(),
      deviceId = prefs.getOrCreateDeviceId(),
    )
  }

  private fun startLiveTelemetryLoop() {
    viewModelScope.launch {
      while (isActive) {
        runSingleProbe()
        delay(3000L)
      }
    }
  }

  fun triggerImmediateProbe() {
    viewModelScope.launch { runSingleProbe() }
  }

  private suspend fun runSingleProbe() {
    val currentUrl = _uiState.value.serverUrl
    val result = ServerDiagnosticsProbe.probe(currentUrl)
    val sample =
      LatencySample(
        timestampMs = System.currentTimeMillis(),
        latencyMs = result.latencyMs,
        isOnline = result.isOnline,
      )
    _uiState.update { state ->
      val updatedHistory = (state.latencyHistory + sample).takeLast(MAX_HISTORY_POINTS)
      state.copy(
        isOnline = result.isOnline,
        isProbing = false,
        latestLatencyMs = result.latencyMs,
        latencyHistory = updatedHistory,
      )
    }
  }

  fun updateServerUrl(newUrl: String) {
    val extractedKey = ServerDiagnosticsProbe.extractKey(newUrl)
    if (!extractedKey.isNullOrBlank()) {
      prefs.saveOneTimeKey(extractedKey)
    }
    prefs.saveServerUrl(newUrl)
    _uiState.update { state ->
      state.copy(
        serverUrl = newUrl,
        savedKey = extractedKey ?: state.savedKey,
        activePreset = detectPreset(newUrl),
        activePort = ServerDiagnosticsProbe.extractPort(newUrl),
        urlValidationError = null,
      )
    }
  }

  fun selectLocalhostPreset() {
    val current = _uiState.value
    val isAlreadyLocalhostRoot =
      current.serverUrl.trimEnd('/') == "http://${UltronPreferences.LOCALHOST_HOST}"
    val nextUrl =
      if (isAlreadyLocalhostRoot && current.savedKey.isNotBlank()) {
        "http://${UltronPreferences.LOCALHOST_HOST}/auto-login?key=${current.savedKey}"
      } else {
        "http://${UltronPreferences.LOCALHOST_HOST}/"
      }
    applyPresetUrl(nextUrl, ActivePreset.LOCALHOST)
  }

  fun selectHotspotPreset() {
    val current = _uiState.value
    val isAlreadyHotspotRoot =
      current.serverUrl.trimEnd('/') == "http://${UltronPreferences.DEFAULT_HOST_IP}"
    val nextUrl =
      if (isAlreadyHotspotRoot && current.savedKey.isNotBlank()) {
        "http://${UltronPreferences.DEFAULT_HOST_IP}/auto-login?key=${current.savedKey}"
      } else {
        "http://${UltronPreferences.DEFAULT_HOST_IP}/"
      }
    applyPresetUrl(nextUrl, ActivePreset.HOTSPOT)
  }

  private fun applyPresetUrl(url: String, preset: ActivePreset) {
    prefs.saveServerUrl(url)
    _uiState.update { state ->
      state.copy(
        serverUrl = url,
        activePreset = preset,
        activePort = ServerDiagnosticsProbe.extractPort(url),
        customHostInput = ServerDiagnosticsProbe.extractHostAndPort(url),
        urlValidationError = null,
        isProbing = true,
      )
    }
    triggerImmediateProbe()
  }

  fun toggleCustomAssembler() {
    _uiState.update { state ->
      val opening = !state.isCustomAssemblerOpen
      state.copy(
        isCustomAssemblerOpen = opening,
        activePreset = if (opening) ActivePreset.CUSTOM else detectPreset(state.serverUrl),
        customHostInput =
          ServerDiagnosticsProbe.extractHostAndPort(state.serverUrl).ifBlank {
            state.customHostInput
          },
        customKeyInput =
          ServerDiagnosticsProbe.extractKey(state.serverUrl) ?: state.savedKey,
      )
    }
  }

  fun updateCustomHostInput(host: String) {
    _uiState.update { it.copy(customHostInput = host) }
  }

  fun updateCustomKeyInput(key: String) {
    _uiState.update { it.copy(customKeyInput = key) }
  }

  fun applyCustomNodeAssembly() {
    val current = _uiState.value
    if (current.customHostInput.isBlank()) {
      _uiState.update { it.copy(urlValidationError = "Enter a valid host or IP:Port") }
      return
    }
    val assembled =
      ServerDiagnosticsProbe.assembleCustomUrl(current.customHostInput, current.customKeyInput)
    if (!ServerDiagnosticsProbe.isValidHttpUrl(assembled)) {
      _uiState.update { it.copy(urlValidationError = "Invalid host or IP:Port format") }
      return
    }
    if (current.customKeyInput.isNotBlank()) {
      prefs.saveOneTimeKey(current.customKeyInput.trim())
    }
    prefs.saveServerUrl(assembled)
    _uiState.update { state ->
      state.copy(
        serverUrl = assembled,
        savedKey = current.customKeyInput.trim().ifBlank { state.savedKey },
        activePreset = detectPreset(assembled),
        activePort = ServerDiagnosticsProbe.extractPort(assembled),
        isCustomAssemblerOpen = false,
        urlValidationError = null,
        isProbing = true,
      )
    }
    triggerImmediateProbe()
  }

  fun toggleWakeLock() {
    _uiState.update { state ->
      val next = !state.isWakeLockAcquired
      prefs.setWakeLockEnabled(next)
      state.copy(isWakeLockAcquired = next)
    }
  }

  fun updateDeviceName(newName: String) {
    prefs.saveDeviceName(newName)
    _uiState.update { it.copy(deviceName = prefs.getDeviceName()) }
  }

  fun connectToDashboard() {
    val normalized = ServerDiagnosticsProbe.normalizeUrl(_uiState.value.serverUrl)
    if (!ServerDiagnosticsProbe.isValidHttpUrl(normalized)) {
      _uiState.update {
        it.copy(urlValidationError = "Enter a valid http:// or https:// server node URL")
      }
      return
    }
    launchDestination(normalized, isBaseRoot = false)
  }

  fun openBaseRoot() {
    val normalized = ServerDiagnosticsProbe.normalizeUrl(_uiState.value.serverUrl)
    if (!ServerDiagnosticsProbe.isValidHttpUrl(normalized)) {
      _uiState.update {
        it.copy(urlValidationError = "Enter a valid http:// or https:// server node URL")
      }
      return
    }
    val baseRoot = ServerDiagnosticsProbe.toBaseRootUrl(normalized)
    launchDestination(baseRoot, isBaseRoot = true)
  }

  fun authenticateAndLaunch() {
    connectToDashboard()
  }

  fun switchDashboardToBaseRoot() {
    val currentDest = _uiState.value.destination
    val sourceUrl =
      if (currentDest is UltronDestination.LiveDashboard) currentDest.targetUrl
      else _uiState.value.serverUrl
    val baseRoot = ServerDiagnosticsProbe.toBaseRootUrl(sourceUrl)
    launchDestination(baseRoot, isBaseRoot = true)
  }

  fun returnToStudio() {
    _uiState.update { it.copy(destination = UltronDestination.ConnectionStudio) }
    triggerImmediateProbe()
  }

  private fun launchDestination(targetUrl: String, isBaseRoot: Boolean) {
    val now = System.currentTimeMillis()
    prefs.saveServerUrl(_uiState.value.serverUrl)
    prefs.saveSessionTimestamp(now)
    _uiState.update { state ->
      state.copy(
        urlValidationError = null,
        isSessionAuthenticated = true,
        lastSessionTimestamp = now,
        destination = UltronDestination.LiveDashboard(targetUrl = targetUrl, isBaseRoot = isBaseRoot),
      )
    }
  }

  private fun detectPreset(url: String): ActivePreset {
    val host = ServerDiagnosticsProbe.extractHostAndPort(url)
    return when {
      host.startsWith("127.0.0.1") || host.startsWith("localhost") -> ActivePreset.LOCALHOST
      host.startsWith("10.141.154.211") -> ActivePreset.HOTSPOT
      else -> ActivePreset.CUSTOM
    }
  }

  companion object {
    private const val MAX_HISTORY_POINTS = 24
  }
}
