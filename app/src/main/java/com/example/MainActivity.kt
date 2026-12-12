package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.system.WakeLockController
import com.example.ui.UltronDestination
import com.example.ui.UltronViewModel
import com.example.ui.screens.ConnectionStudioScreen
import com.example.ui.screens.DashboardWebViewScreen
import com.example.ui.theme.UltronControlTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      UltronControlTheme {
        val viewModel: UltronViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        val wakeLockController = remember { WakeLockController(applicationContext) }

        LaunchedEffect(uiState.isWakeLockAcquired) {
          wakeLockController.setWakeLock(this@MainActivity, uiState.isWakeLockAcquired)
        }

        DisposableEffect(Unit) {
          onDispose {
            wakeLockController.release()
          }
        }

        AnimatedContent(
          targetState = uiState.destination,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "ultron_root_nav",
        ) { destination ->
          when (destination) {
            is UltronDestination.ConnectionStudio -> {
              ConnectionStudioScreen(
                uiState = uiState,
                onUrlChange = viewModel::updateServerUrl,
                onSelectLocalhost = viewModel::selectLocalhostPreset,
                onSelectHotspot = viewModel::selectHotspotPreset,
                onToggleCustomAssembler = viewModel::toggleCustomAssembler,
                onCustomHostChange = viewModel::updateCustomHostInput,
                onCustomKeyChange = viewModel::updateCustomKeyInput,
                onApplyCustomNode = viewModel::applyCustomNodeAssembly,
                onConnectDashboard = viewModel::connectToDashboard,
                onOpenBaseRoot = viewModel::openBaseRoot,
                onToggleWakeLock = viewModel::toggleWakeLock,
                onRefreshProbe = viewModel::triggerImmediateProbe,
                onUpdateDeviceName = viewModel::updateDeviceName,
                onAuthenticateLaunch = viewModel::authenticateAndLaunch,
              )
            }
            is UltronDestination.LiveDashboard -> {
              DashboardWebViewScreen(
                targetUrl = destination.targetUrl,
                isBaseRoot = destination.isBaseRoot,
                onBackToStudio = viewModel::returnToStudio,
                onSwitchToBaseRoot = viewModel::switchDashboardToBaseRoot,
              )
            }
          }
        }
      }
    }
  }
}
