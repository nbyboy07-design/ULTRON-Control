package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkPing
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.ActivePreset
import com.example.ui.UltronUiState
import com.example.ui.components.CyberShieldEmblem
import com.example.ui.components.GlassCommandCard
import com.example.ui.components.LatencyWaveformGraph
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanBorder
import com.example.ui.theme.CyanBorderStrong
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.PrimaryBlueEnd
import com.example.ui.theme.PrimaryBlueStart
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseBorder
import com.example.ui.theme.RoseOffline
import com.example.ui.theme.RoseSurface
import com.example.ui.theme.SlateButtonDark
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SlateInputSurface
import com.example.ui.theme.SubtleSlate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConnectionStudioScreen(
  uiState: UltronUiState,
  onUrlChange: (String) -> Unit,
  onSelectLocalhost: () -> Unit,
  onSelectHotspot: () -> Unit,
  onToggleCustomAssembler: () -> Unit,
  onCustomHostChange: (String) -> Unit,
  onCustomKeyChange: (String) -> Unit,
  onApplyCustomNode: () -> Unit,
  onConnectDashboard: () -> Unit,
  onOpenBaseRoot: () -> Unit,
  onToggleWakeLock: () -> Unit,
  onRefreshProbe: () -> Unit,
  onUpdateDeviceName: (String) -> Unit,
  onAuthenticateLaunch: () -> Unit,
) {
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  var showEditDeviceDialog by remember { mutableStateOf(false) }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(ObsidianBackground)
  ) {
    // Ambient radial cyan glow behind the top shield emblem
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(300.dp)
          .background(
            Brush.radialGradient(
              colors = listOf(CyanGlow, Color.Transparent),
              radius = 520f,
            )
          )
    )

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Header & Branding
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(top = 6.dp),
        ) {
          CyberShieldEmblem(isOnline = uiState.isOnline, size = 84.dp)
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = stringResource(R.string.brand_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.brand_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MutedSlate,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(14.dp))

          // Side-by-side live status pills
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val latencyText =
              when {
                uiState.isProbing && uiState.latencyHistory.isEmpty() -> "PROBING..."
                uiState.isOnline && uiState.latestLatencyMs != null ->
                  "ONLINE • ${uiState.latestLatencyMs}ms LATENCY"
                else -> "OFFLINE"
              }
            val onlineDot =
              when {
                uiState.isProbing && uiState.latencyHistory.isEmpty() -> ElectricCyan
                uiState.isOnline -> EmeraldActive
                else -> RoseOffline
              }
            val onlineBg =
              when {
                uiState.isProbing && uiState.latencyHistory.isEmpty() -> Color(0x1F38BDF8)
                uiState.isOnline -> EmeraldSurface
                else -> RoseSurface
              }
            val onlineBorder =
              when {
                uiState.isProbing && uiState.latencyHistory.isEmpty() -> CyanBorder
                uiState.isOnline -> EmeraldBorder
                else -> RoseBorder
              }

            LiveStatusPill(
              label = latencyText,
              dotColor = onlineDot,
              backgroundColor = onlineBg,
              borderColor = onlineBorder,
              modifier = Modifier.testTag("status_pill_latency"),
            )

            LiveStatusPill(
              label =
                if (uiState.isSessionAuthenticated) {
                  stringResource(R.string.status_authenticated)
                } else {
                  stringResource(R.string.status_ready)
                },
              dotColor = if (uiState.isSessionAuthenticated) EmeraldActive else ElectricCyan,
              backgroundColor = if (uiState.isSessionAuthenticated) EmeraldSurface else Color(0x1A38BDF8),
              borderColor = if (uiState.isSessionAuthenticated) EmeraldBorder else CyanBorder,
              modifier = Modifier.testTag("status_pill_session"),
            )
          }
        }

        // CARD 1: Server Connection Studio
        GlassCommandCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Hub,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.card_connection_title),
                style = MaterialTheme.typography.titleMedium,
              )
            }
            Text(
              text = "NODE STUDIO",
              style = MaterialTheme.typography.labelSmall,
              color = ElectricCyan,
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = stringResource(R.string.label_active_node_url),
            style = MaterialTheme.typography.labelMedium,
            color = MutedSlate,
          )
          Spacer(modifier = Modifier.height(6.dp))

          OutlinedTextField(
            value = uiState.serverUrl,
            onValueChange = onUrlChange,
            modifier = Modifier.fillMaxWidth().testTag("server_url_input"),
            singleLine = true,
            textStyle =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = PureWhite,
                fontSize = 12.5.sp,
              ),
            placeholder = {
              Text(
                text = "http://10.141.154.211:8000/auto-login?key=...",
                style = MaterialTheme.typography.bodySmall,
                color = SubtleSlate,
              )
            },
            trailingIcon = {
              IconButton(
                onClick = {
                  clipboardManager.setText(AnnotatedString(uiState.serverUrl))
                  Toast.makeText(context, "Node URL copied", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.testTag("copy_node_url_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = "Copy server URL",
                  tint = MutedSlate,
                  modifier = Modifier.size(18.dp),
                )
              }
            },
            isError = uiState.urlValidationError != null,
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions =
              KeyboardActions(
                onGo = {
                  focusManager.clearFocus()
                  onConnectDashboard()
                }
              ),
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SlateInputSurface,
                unfocusedContainerColor = SlateInputSurface,
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = CyanBorder,
                errorBorderColor = RoseOffline,
                cursorColor = ElectricCyan,
              ),
          )

          if (uiState.urlValidationError != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = uiState.urlValidationError,
              style = MaterialTheme.typography.bodySmall,
              color = RoseOffline,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Quick-toggle Presets
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            PresetPill(
              label = "Localhost (127.0.0.1)",
              selected = uiState.activePreset == ActivePreset.LOCALHOST && !uiState.isCustomAssemblerOpen,
              onClick = onSelectLocalhost,
              modifier = Modifier.testTag("preset_localhost_pill"),
            )
            PresetPill(
              label = "Hotspot IP (10.141.154.211)",
              selected = uiState.activePreset == ActivePreset.HOTSPOT && !uiState.isCustomAssemblerOpen,
              onClick = onSelectHotspot,
              modifier = Modifier.testTag("preset_hotspot_pill"),
            )
            PresetPill(
              label = "Custom Node",
              selected = uiState.isCustomAssemblerOpen || uiState.activePreset == ActivePreset.CUSTOM,
              icon = Icons.Filled.Tune,
              onClick = onToggleCustomAssembler,
              modifier = Modifier.testTag("preset_custom_pill"),
            )
          }

          // Inline Custom Node (IP:Port + One-Time Key) Assembler
          AnimatedVisibility(
            visible = uiState.isCustomAssemblerOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
          ) {
            Column(
              modifier =
                Modifier
                  .padding(top = 12.dp)
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(SlateInputSurface)
                  .border(1.dp, CyanBorderStrong, RoundedCornerShape(14.dp))
                  .padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "CUSTOM NODE & ONE-TIME KEY ASSEMBLER",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = uiState.customHostInput,
                  onValueChange = onCustomHostChange,
                  modifier = Modifier.weight(1.35f).testTag("custom_host_input"),
                  label = { Text("IP : Port", fontSize = 11.sp) },
                  singleLine = true,
                  textStyle =
                    MaterialTheme.typography.bodySmall.copy(
                      fontFamily = JetBrainsMonoFontFamily,
                      color = PureWhite,
                    ),
                  shape = RoundedCornerShape(10.dp),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = ElectricCyan,
                      unfocusedBorderColor = CyanBorder,
                      focusedLabelColor = ElectricCyan,
                      unfocusedLabelColor = MutedSlate,
                    ),
                )
                OutlinedTextField(
                  value = uiState.customKeyInput,
                  onValueChange = onCustomKeyChange,
                  modifier = Modifier.weight(1f).testTag("custom_key_input"),
                  label = { Text("One-Time Key", fontSize = 11.sp) },
                  singleLine = true,
                  textStyle =
                    MaterialTheme.typography.bodySmall.copy(
                      fontFamily = JetBrainsMonoFontFamily,
                      color = PureWhite,
                    ),
                  shape = RoundedCornerShape(10.dp),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = ElectricCyan,
                      unfocusedBorderColor = CyanBorder,
                      focusedLabelColor = ElectricCyan,
                      unfocusedLabelColor = MutedSlate,
                    ),
                )
              }
              Button(
                onClick = {
                  focusManager.clearFocus()
                  onApplyCustomNode()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_custom_node_button"),
                shape = RoundedCornerShape(10.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = ObsidianBackground,
                  ),
              ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Assemble & Apply Node URL", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = stringResource(R.string.helper_session_cookie),
            style = MaterialTheme.typography.bodySmall,
            color = MutedSlate,
            lineHeight = 17.sp,
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Two Side-by-Side Action Buttons
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = {
                focusManager.clearFocus()
                onConnectDashboard()
              },
              modifier =
                Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("connect_dashboard_button"),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlueStart),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Connect to Dashboard",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            OutlinedButton(
              onClick = {
                focusManager.clearFocus()
                onOpenBaseRoot()
              },
              modifier =
                Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("open_base_root_button"),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 10.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, CyanBorderStrong),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = SlateButtonDark,
                  contentColor = PureWhite,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.Public,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Open Base Root",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // CARD 2: Host & Network Diagnostics (Live Working Telemetry)
        GlassCommandCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.NetworkPing,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.card_diagnostics_title),
                style = MaterialTheme.typography.titleMedium,
              )
            }
            IconButton(
              onClick = onRefreshProbe,
              modifier = Modifier.size(36.dp).testTag("refresh_probe_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Ping server now",
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // 4-Grid Status Badges
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              DiagnosticTile(
                icon = Icons.Filled.Terminal,
                label = "Termux Daemon",
                value = if (uiState.isOnline) "ACTIVE" else "UNREACHABLE",
                accentColor = if (uiState.isOnline) EmeraldActive else RoseOffline,
                modifier = Modifier.weight(1f).testTag("diag_termux_daemon"),
              )
              DiagnosticTile(
                icon = Icons.Filled.Timer,
                label = "Wakelock Status",
                value = if (uiState.isWakeLockAcquired) "ACQUIRED" else "RELEASED",
                accentColor = if (uiState.isWakeLockAcquired) EmeraldActive else AmberWarning,
                subtitleHint = "Tap to toggle",
                onClick = onToggleWakeLock,
                modifier = Modifier.weight(1f).testTag("wakelock_toggle_card"),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              DiagnosticTile(
                icon = Icons.Filled.SettingsEthernet,
                label = "Active Port",
                value = uiState.activePort,
                accentColor = ElectricCyan,
                modifier = Modifier.weight(1f).testTag("diag_active_port"),
              )
              DiagnosticTile(
                icon = Icons.Filled.Devices,
                label = "Clients",
                value =
                  if (uiState.connectedClientsCount > 0) "${uiState.connectedClientsCount} Connected"
                  else "0 Connected",
                accentColor = if (uiState.connectedClientsCount > 0) EmeraldActive else MutedSlate,
                modifier = Modifier.weight(1f).testTag("diag_clients_count"),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          LatencyWaveformGraph(
            samples = uiState.latencyHistory,
            isOnline = uiState.isOnline,
            latestLatencyMs = uiState.latestLatencyMs,
          )
        }

        // CARD 3: Authorized Device Identity
        GlassCommandCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Lan,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.card_device_title),
                style = MaterialTheme.typography.titleMedium,
              )
            }
            uiState.formattedSessionTime?.let { ts ->
              Text(
                text = "LAST: $ts",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldActive,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(SlateInputSurface)
                .border(1.dp, CyanBorder, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color(0x1F38BDF8))
                  .border(1.dp, CyanBorder, RoundedCornerShape(12.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.Smartphone,
                contentDescription = "Authorized smartphone",
                tint = ElectricCyan,
                modifier = Modifier.size(24.dp),
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Authorized Device: ${uiState.deviceName}",
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = "Device ID: ${uiState.deviceId}",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            IconButton(
              onClick = { showEditDeviceDialog = true },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_device_name_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit device name",
                tint = MutedSlate,
                modifier = Modifier.size(18.dp),
              )
            }

            IconButton(
              onClick = {
                clipboardManager.setText(AnnotatedString(uiState.deviceId))
                Toast.makeText(context, "Device ID copied", Toast.LENGTH_SHORT).show()
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_device_id_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = "Copy device ID",
                tint = MutedSlate,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        // Bottom Primary CTA Button
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(56.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(
                brush = Brush.horizontalGradient(colors = listOf(PrimaryBlueStart, PrimaryBlueEnd))
              )
              .border(1.dp, CyanBorderStrong, RoundedCornerShape(16.dp))
              .clickable(onClick = {
                focusManager.clearFocus()
                onAuthenticateLaunch()
              })
              .testTag("launch_ultron_cta"),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = null,
              tint = PureWhite,
              modifier = Modifier.size(19.dp),
            )
            Text(
              text = stringResource(R.string.cta_authenticate_launch),
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
              ),
              color = PureWhite,
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
      }
    }
  }

  if (showEditDeviceDialog) {
    EditDeviceNameDialog(
      initialName = uiState.deviceName,
      onDismiss = { showEditDeviceDialog = false },
      onSave = { updated ->
        onUpdateDeviceName(updated)
        showEditDeviceDialog = false
      },
    )
  }
}

@Composable
private fun LiveStatusPill(
  label: String,
  dotColor: Color,
  backgroundColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(999.dp)
  Row(
    modifier =
      modifier
        .clip(shape)
        .background(backgroundColor)
        .border(1.dp, borderColor, shape)
        .padding(horizontal = 11.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = PureWhite,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun PresetPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  val shape = RoundedCornerShape(999.dp)
  val bg = if (selected) Color(0x2B38BDF8) else SlateInputSurface
  val border = if (selected) ElectricCyan else CyanBorder
  Row(
    modifier =
      modifier
        .clip(shape)
        .background(bg)
        .border(1.dp, border, shape)
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) ElectricCyan else MutedSlate,
        modifier = Modifier.size(14.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) ElectricCyan else MutedSlate,
    )
  }
}

@Composable
private fun DiagnosticTile(
  icon: ImageVector,
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
  subtitleHint: String? = null,
  onClick: (() -> Unit)? = null,
) {
  val shape = RoundedCornerShape(14.dp)
  val baseModifier =
    modifier
      .clip(shape)
      .background(SlateInputSurface)
      .border(1.dp, CyanBorder, shape)
      .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
      .padding(12.dp)

  Column(modifier = baseModifier) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = accentColor,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MutedSlate,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium.copy(
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
        ),
        color = accentColor,
      )
      if (subtitleHint != null) {
        Text(
          text = subtitleHint,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
          color = SubtleSlate,
        )
      }
    }
  }
}

@Composable
private fun EditDeviceNameDialog(
  initialName: String,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var text by remember { mutableStateOf(initialName) }
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = SlateCardSurface,
    titleContentColor = PureWhite,
    textContentColor = MutedSlate,
    title = { Text("Authorized Device Name", style = MaterialTheme.typography.titleMedium) },
    text = {
      OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        singleLine = true,
        label = { Text("Device Label") },
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCyan,
            unfocusedBorderColor = CyanBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
          ),
      )
    },
    confirmButton = {
      Button(
        onClick = { onSave(text) },
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlueStart),
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = MutedSlate)
      }
    },
  )
}
