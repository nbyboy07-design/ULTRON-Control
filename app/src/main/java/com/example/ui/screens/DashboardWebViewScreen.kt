package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanBorder
import com.example.ui.theme.CyanBorderStrong
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.PrimaryBlueStart
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBorder
import com.example.ui.theme.RoseOffline
import com.example.ui.theme.RoseSurface
import com.example.ui.theme.SlateButtonDark
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SlateInputSurface
import kotlinx.coroutines.delay

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun DashboardWebViewScreen(
  targetUrl: String,
  isBaseRoot: Boolean,
  onBackToStudio: () -> Unit,
  onSwitchToBaseRoot: () -> Unit,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var currentUrl by remember(targetUrl) { mutableStateOf(targetUrl) }
  var loadProgress by remember { mutableIntStateOf(0) }
  var isLoading by remember { mutableStateOf(true) }
  var pageCommitted by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isPillExpanded by remember { mutableStateOf(false) }
  var reloadTrigger by remember { mutableIntStateOf(0) }

  // Watchdog timeout: if page does not commit within 10s, surface troubleshooting overlay
  LaunchedEffect(targetUrl, reloadTrigger, isLoading) {
    if (isLoading && !pageCommitted && errorMessage == null) {
      delay(10_000L)
      if (isLoading && !pageCommitted && errorMessage == null) {
        errorMessage = "Connection timed out after 10s (Host unreachable)"
        isLoading = false
      }
    }
  }

  BackHandler {
    val wv = webViewRef
    if (wv != null && wv.canGoBack() && errorMessage == null) {
      wv.goBack()
    } else {
      onBackToStudio()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      try {
        CookieManager.getInstance().flush()
      } catch (_: Throwable) {
      }
      webViewRef?.apply {
        stopLoading()
        destroy()
      }
      webViewRef = null
    }
  }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(ObsidianBackground)
        .statusBarsPadding()
        .navigationBarsPadding(),
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize().testTag("ultron_webview"),
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          setBackgroundColor(android.graphics.Color.parseColor("#080D1A"))

          val cookieManager = CookieManager.getInstance()
          cookieManager.setAcceptCookie(true)
          cookieManager.setAcceptThirdPartyCookies(this, true)

          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = true
            displayZoomControls = false
            allowFileAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            cacheMode = WebSettings.LOAD_DEFAULT
          }

          webChromeClient =
            object : WebChromeClient() {
              override fun onProgressChanged(view: WebView?, newProgress: Int) {
                loadProgress = newProgress
                if (newProgress >= 100) {
                  isLoading = false
                }
              }
            }

          webViewClient =
            object : WebViewClient() {
              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if (url != null) currentUrl = url
                isLoading = true
                pageCommitted = false
                errorMessage = null
              }

              override fun onPageCommitVisible(view: WebView?, url: String?) {
                super.onPageCommitVisible(view, url)
                pageCommitted = true
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url != null) currentUrl = url
                isLoading = false
                pageCommitted = true
                try {
                  CookieManager.getInstance().flush()
                } catch (_: Throwable) {
                }
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                  isLoading = false
                  errorMessage = error?.description?.toString()?.ifBlank { null }
                    ?: "Server unreachable or connection refused"
                }
              }

              override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?,
              ) {
                super.onReceivedHttpError(view, request, errorResponse)
                val code = errorResponse?.statusCode ?: return
                if (request?.isForMainFrame == true && code >= 502) {
                  isLoading = false
                  errorMessage = "Gateway/Server Error (HTTP $code)"
                }
              }
            }

          webViewRef = this
          tag = targetUrl
          loadUrl(targetUrl)
        }
      },
      update = { webView ->
        if (webView.tag != targetUrl) {
          webView.tag = targetUrl
          errorMessage = null
          isLoading = true
          pageCommitted = false
          webView.loadUrl(targetUrl)
        }
      },
    )

    // Top linear loading progress bar
    AnimatedVisibility(
      visible = isLoading && errorMessage == null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      LinearProgressIndicator(
        progress = { (loadProgress.coerceIn(5, 100)) / 100f },
        modifier = Modifier.fillMaxWidth().height(3.dp),
        color = ElectricCyan,
        trackColor = ObsidianBackground,
      )
    }

    // Hinglish / Hindi Troubleshooting Overlay on unreachable/timeout
    AnimatedVisibility(
      visible = errorMessage != null,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      TroubleshootingOverlay(
        targetUrl = currentUrl,
        errorDetail = errorMessage ?: "Connection refused",
        isBaseRoot = isBaseRoot,
        onRetry = {
          errorMessage = null
          isLoading = true
          pageCommitted = false
          reloadTrigger++
          webViewRef?.loadUrl(currentUrl)
        },
        onTryBaseRoot = {
          errorMessage = null
          isLoading = true
          pageCommitted = false
          onSwitchToBaseRoot()
        },
        onBackToStudio = onBackToStudio,
      )
    }

    // Minimal Collapsible Floating Control Pill
    Box(
      modifier =
        Modifier
          .align(Alignment.TopEnd)
          .padding(top = 12.dp, end = 12.dp),
    ) {
      AnimatedContent(targetState = isPillExpanded, label = "floating_pill_anim") { expanded ->
        if (!expanded) {
          val statusDotColor =
            when {
              errorMessage != null -> RoseOffline
              isLoading -> ElectricCyan
              else -> EmeraldActive
            }
          val statusLabel =
            when {
              errorMessage != null -> "ULTRON • Offline"
              isLoading -> "ULTRON • Syncing"
              else -> "ULTRON • Connected"
            }

          Row(
            modifier =
              Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(SlateCardSurface.copy(alpha = 0.92f))
                .border(1.dp, CyanBorderStrong, RoundedCornerShape(999.dp))
                .clickable { isPillExpanded = true }
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .testTag("floating_studio_pill"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusDotColor))
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.labelSmall,
              color = PureWhite,
              fontWeight = FontWeight.SemiBold,
            )
            Icon(
              imageVector = Icons.Filled.Menu,
              contentDescription = "Open Studio menu",
              tint = ElectricCyan,
              modifier = Modifier.size(16.dp),
            )
          }
        } else {
          Column(
            modifier =
              Modifier
                .widthIn(min = 210.dp, max = 260.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(SlateCardSurface.copy(alpha = 0.96f))
                .border(1.dp, CyanBorderStrong, RoundedCornerShape(18.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "ULTRON COMMAND",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
              )
              IconButton(
                onClick = { isPillExpanded = false },
                modifier = Modifier.size(32.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = "Collapse controls",
                  tint = MutedSlate,
                  modifier = Modifier.size(16.dp),
                )
              }
            }

            PillMenuAction(
              icon = Icons.AutoMirrored.Filled.ArrowBack,
              label = "Back to Studio",
              tint = ElectricCyan,
              onClick = {
                isPillExpanded = false
                onBackToStudio()
              },
              modifier = Modifier.testTag("pill_back_studio"),
            )
            PillMenuAction(
              icon = Icons.Filled.Refresh,
              label = "Reload Page",
              tint = PureWhite,
              onClick = {
                isPillExpanded = false
                errorMessage = null
                isLoading = true
                pageCommitted = false
                webViewRef?.reload()
              },
              modifier = Modifier.testTag("pill_reload"),
            )
            if (!isBaseRoot) {
              PillMenuAction(
                icon = Icons.Filled.Public,
                label = "Switch to Base Root",
                tint = EmeraldActive,
                onClick = {
                  isPillExpanded = false
                  onSwitchToBaseRoot()
                },
                modifier = Modifier.testTag("pill_base_root"),
              )
            }
            PillMenuAction(
              icon = Icons.Filled.ContentCopy,
              label = "Copy Active URL",
              tint = MutedSlate,
              onClick = {
                clipboardManager.setText(AnnotatedString(currentUrl))
                Toast.makeText(context, "Active URL copied", Toast.LENGTH_SHORT).show()
                isPillExpanded = false
              },
              modifier = Modifier.testTag("pill_copy_url"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PillMenuAction(
  icon: ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(SlateInputSurface)
        .border(1.dp, CyanBorder, RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    Text(text = label, style = MaterialTheme.typography.bodySmall, color = PureWhite)
  }
}

@Composable
private fun TroubleshootingOverlay(
  targetUrl: String,
  errorDetail: String,
  isBaseRoot: Boolean,
  onRetry: () -> Unit,
  onTryBaseRoot: () -> Unit,
  onBackToStudio: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(ObsidianBackground.copy(alpha = 0.96f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(SlateCardSurface)
          .border(1.dp, RoseBorder, RoundedCornerShape(22.dp))
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(RoseSurface)
            .border(1.dp, RoseBorder, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.WifiOff,
          contentDescription = "Server unreachable",
          tint = RoseOffline,
          modifier = Modifier.size(28.dp),
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Node Unreachable / Connection Failed",
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = errorDetail,
        style = MaterialTheme.typography.labelMedium,
        color = RoseOffline,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = targetUrl,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
        color = ElectricCyan,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(16.dp))

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SlateInputSurface)
            .border(1.dp, CyanBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "TROUBLESHOOTING GUIDE (HINGLISH)",
          style = MaterialTheme.typography.labelSmall,
          color = AmberWarning,
        )
        TroubleshootingStep(
          number = "1",
          text = "Termux app ko background mein open rakhein aur notification panel mein 'Acquire Wakelock' ON rakhein.",
        )
        TroubleshootingStep(
          number = "2",
          text = "Check karein ki dono devices same Hotspot / Wi-Fi network par hain (e.g. 10.141.154.211 ya Localhost 127.0.0.1).",
        )
        TroubleshootingStep(
          number = "3",
          text = "Agar server port 8000 par chal raha hai aur link expire ho gaya hai, to 'Open Base Root' button try karein.",
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Button(
        onClick = onRetry,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("webview_retry_button"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlueStart),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Retry Connection", fontWeight = FontWeight.SemiBold)
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (!isBaseRoot) {
          OutlinedButton(
            onClick = onTryBaseRoot,
            modifier = Modifier.weight(1f).height(48.dp).testTag("webview_baseroot_button"),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CyanBorderStrong),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SlateButtonDark),
          ) {
            Text("Base Root", color = PureWhite, fontSize = 13.sp)
          }
        }
        TextButton(
          onClick = onBackToStudio,
          modifier = Modifier.weight(1f).height(48.dp).testTag("webview_back_studio_button"),
        ) {
          Text("Back to Studio", color = ElectricCyan, fontSize = 13.sp)
        }
      }
    }
  }
}

@Composable
private fun TroubleshootingStep(number: String, text: String) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Box(
      modifier =
        Modifier
          .size(20.dp)
          .clip(CircleShape)
          .background(Color(0x2638BDF8)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = number,
        style = MaterialTheme.typography.labelSmall,
        color = ElectricCyan,
        fontWeight = FontWeight.Bold,
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall,
      color = MutedSlate,
      lineHeight = 17.sp,
    )
  }
}
