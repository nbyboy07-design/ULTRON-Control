package com.example.network

import android.net.Uri
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class ProbeResult(
  val isOnline: Boolean,
  val latencyMs: Int?,
  val errorMessage: String? = null,
)

object ServerDiagnosticsProbe {
  private val client =
    OkHttpClient.Builder()
      .connectTimeout(1800, TimeUnit.MILLISECONDS)
      .readTimeout(1800, TimeUnit.MILLISECONDS)
      .writeTimeout(1800, TimeUnit.MILLISECONDS)
      .followRedirects(false)
      .build()

  suspend fun probe(rawUrl: String): ProbeResult =
    withContext(Dispatchers.IO) {
      val parsed = parseNormalizedUri(rawUrl)
        ?: return@withContext ProbeResult(
          isOnline = false,
          latencyMs = null,
          errorMessage = "Invalid URL format",
        )

      val host = parsed.host
      val port = resolvePort(parsed)
      val baseRoot = toBaseRootUrl(rawUrl)

      // 1. Try fast HTTP probe first (works cleanly even on self-hosted Termux endpoints)
      val startNanos = System.nanoTime()
      try {
        val request = Request.Builder().url(baseRoot).get().build()
        client.newCall(request).execute().use { response ->
          val elapsedMs = ((System.nanoTime() - startNanos) / 1_000_000L).toInt().coerceAtLeast(1)
          // Any HTTP response (200..499) confirms the daemon is listening and reachable
          if (response.code in 100..599) {
            return@withContext ProbeResult(isOnline = true, latencyMs = elapsedMs)
          }
        }
      } catch (_: IOException) {
        // Fallback to raw TCP socket check below
      } catch (_: IllegalArgumentException) {
        return@withContext ProbeResult(
          isOnline = false,
          latencyMs = null,
          errorMessage = "Invalid endpoint URL",
        )
      }

      // 2. Fallback TCP socket handshake check to host:port
      if (!host.isNullOrBlank()) {
        val tcpStart = System.nanoTime()
        try {
          Socket().use { socket ->
            socket.connect(InetSocketAddress(host, port), 1600)
          }
          val elapsedMs = ((System.nanoTime() - tcpStart) / 1_000_000L).toInt().coerceAtLeast(1)
          return@withContext ProbeResult(isOnline = true, latencyMs = elapsedMs)
        } catch (e: Exception) {
          return@withContext ProbeResult(
            isOnline = false,
            latencyMs = null,
            errorMessage = e.localizedMessage ?: "Connection timed out",
          )
        }
      }

      ProbeResult(isOnline = false, latencyMs = null, errorMessage = "Host unreachable")
    }

  fun isValidHttpUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return false
    val uri = parseNormalizedUri(trimmed) ?: return false
    val scheme = uri.scheme?.lowercase()
    return (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
  }

  fun normalizeUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return ""
    return if (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true)
    ) {
      trimmed
    } else {
      "http://$trimmed"
    }
  }

  fun toBaseRootUrl(rawUrl: String): String {
    val uri = parseNormalizedUri(rawUrl) ?: return normalizeUrl(rawUrl)
    val scheme = uri.scheme ?: "http"
    val host = uri.host ?: return normalizeUrl(rawUrl)
    val portPart = if (uri.port != -1) ":${uri.port}" else ""
    return "$scheme://$host$portPart/"
  }

  fun extractPort(rawUrl: String): String {
    val uri = parseNormalizedUri(rawUrl) ?: return "8000"
    return resolvePort(uri).toString()
  }

  fun extractHostAndPort(rawUrl: String): String {
    val uri = parseNormalizedUri(rawUrl) ?: return ""
    val host = uri.host ?: return ""
    return if (uri.port != -1) "$host:${uri.port}" else host
  }

  fun extractKey(rawUrl: String): String? {
    val uri = parseNormalizedUri(rawUrl) ?: return null
    return uri.getQueryParameter("key")?.takeIf { it.isNotBlank() }
  }

  fun assembleCustomUrl(hostOrAddress: String, oneTimeKey: String): String {
    val cleanHost =
      hostOrAddress
        .trim()
        .removePrefix("http://")
        .removePrefix("https://")
        .trimEnd('/')
    val scheme = if (hostOrAddress.trim().startsWith("https://", ignoreCase = true)) "https" else "http"
    val base = "$scheme://$cleanHost"
    val cleanKey = oneTimeKey.trim()
    return if (cleanKey.isNotEmpty()) {
      "$base/auto-login?key=$cleanKey"
    } else {
      "$base/"
    }
  }

  private fun parseNormalizedUri(rawUrl: String): Uri? {
    val normalized = normalizeUrl(rawUrl)
    if (normalized.isBlank()) return null
    return try {
      Uri.parse(normalized)
    } catch (_: Exception) {
      null
    }
  }

  private fun resolvePort(uri: Uri): Int {
    if (uri.port != -1) return uri.port
    return if (uri.scheme.equals("https", ignoreCase = true)) 443 else 80
  }
}
