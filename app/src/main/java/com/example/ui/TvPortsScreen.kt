package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MenuButtonBehavior
import com.example.model.RemoteCommand
import com.example.model.SmartTvBrand
import com.example.model.SwitchFeedback
import com.example.model.TvPort
import com.example.model.TvPortsUiState
import com.example.ui.components.EditPortModal
import com.example.ui.components.QuickInputMenuOverlay
import com.example.ui.components.RemoteControlModal
import com.example.ui.components.SmartTvSettingsModal
import com.example.ui.components.TvActionChip
import com.example.ui.components.TvPortCard
import com.example.ui.components.connectionBadge
import com.example.ui.components.portAccentColor
import com.example.ui.components.portIcon
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.FireAmber
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TvPortsScreen(
  uiState: TvPortsUiState,
  onHardwareKeyDown: (Int) -> Boolean,
  onSelectPort: (TvPort) -> Unit,
  onRemoteCommand: (RemoteCommand) -> Unit,
  onToggleQuickMenu: () -> Unit,
  onDismissQuickMenu: () -> Unit,
  onOpenSystemPicker: () -> Unit,
  onOpenRemoteControl: () -> Unit,
  onCloseRemoteControl: () -> Unit,
  onOpenSettings: () -> Unit,
  onCloseSettings: () -> Unit,
  onSaveSettings: (com.example.model.SmartTvConfig) -> Unit,
  onResetDefaultPorts: () -> Unit,
  onEditPort: (TvPort) -> Unit,
  onSaveEditedPort: (TvPort) -> Unit,
  onCancelEditPort: () -> Unit,
  onStartAddCustomPort: () -> Unit,
  onAddCustomPort: (String, String, com.example.model.PortType, Int, String) -> Unit,
  onCancelAddCustomPort: () -> Unit,
  onRefreshHardware: () -> Unit,
  onDismissFeedback: () -> Unit,
) {
  val firstCardFocusRequester = remember { FocusRequester() }

  LaunchedEffect(uiState.hardwareStatus.isTvDevice) {
    if (uiState.hardwareStatus.isTvDevice) {
      runCatching { firstCardFocusRequester.requestFocus() }
    }
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(ObsidianDeep)
        .onPreviewKeyEvent { keyEvent ->
          if (
            keyEvent.type == KeyEventType.KeyDown &&
              keyEvent.nativeKeyEvent.repeatCount == 0
          ) {
            onHardwareKeyDown(keyEvent.nativeKeyEvent.keyCode)
          } else {
            false
          }
        }
  ) {
    // Atmospheric generated circuit backdrop
    Image(
      painter = painterResource(id = R.drawable.img_tv_banner_bg_1796085385723),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().alpha(0.18f),
    )

    // Radial obsidian / cyan / amber depth vignette
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  ObsidianDeep.copy(alpha = 0.72f),
                  ObsidianDeep.copy(alpha = 0.88f),
                  ObsidianDeep.copy(alpha = 0.96f),
                )
            )
          )
    )

    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .navigationBarsPadding()
    ) {
      val isLargeTvScreen = maxWidth >= 840.dp
      val isMediumScreen = maxWidth >= 560.dp
      val columns =
        when {
          isLargeTvScreen -> 3
          isMediumScreen -> 2
          else -> 1
        }
      val horizontalPadding = if (isLargeTvScreen) 36.dp else 18.dp
      val enabledPorts = uiState.enabledPorts

      LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding =
          PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = if (isLargeTvScreen) 24.dp else 16.dp,
            bottom = 28.dp,
          ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 1280.dp).align(Alignment.TopCenter),
      ) {
        // Header + Fire Stick 3-lines remote badge
        item(span = { GridItemSpan(columns) }) {
          HeaderSection(
            uiState = uiState,
            isCompact = !isMediumScreen,
            onToggleQuickMenu = onToggleQuickMenu,
            onOpenRemoteControl = onOpenRemoteControl,
            onOpenSettings = onOpenSettings,
            onStartAddCustomPort = onStartAddCustomPort,
            onOpenSystemPicker = onOpenSystemPicker,
            onRefreshHardware = onRefreshHardware,
          )
        }

        // Live Active Port Hero Banner + Switch Feedback
        item(span = { GridItemSpan(columns) }) {
          ActivePortHeroBanner(
            activePort = uiState.activePort,
            uiState = uiState,
            onToggleQuickMenu = onToggleQuickMenu,
            onDismissFeedback = onDismissFeedback,
          )
        }

        // Port Cards Grid (HDMI 1, HDMI 2, HDMI 3, USB, TV, AV, ...)
        itemsIndexed(enabledPorts, key = { _, port -> port.id }) { index, port ->
          TvPortCard(
            port = port,
            isActive = port.id == uiState.activePortId,
            onSelect = { onSelectPort(port) },
            onEdit = { onEditPort(port) },
            modifier =
              if (index == 0) Modifier.focusRequester(firstCardFocusRequester) else Modifier,
          )
        }
      }
    }

    // 3-Lines Remote Menu Overlay (KEYCODE_MENU)
    QuickInputMenuOverlay(
      visible = uiState.isQuickMenuOpen,
      ports = uiState.enabledPorts,
      activePortId = uiState.activePortId,
      onSelectPort = onSelectPort,
      onOpenSystemPicker = onOpenSystemPicker,
      onOpenSettings = onOpenSettings,
      onDismiss = onDismissQuickMenu,
    )

    // Full Remote Control Modal (all Fire Stick remote buttons)
    if (uiState.isRemoteControlOpen) {
      RemoteControlModal(
        ports = uiState.enabledPorts,
        activePortId = uiState.activePortId,
        volumePercent = uiState.volumePercent,
        isMuted = uiState.isMuted,
        lastRemoteKeyLabel = uiState.lastRemoteKeyLabel,
        onRemoteCommand = onRemoteCommand,
        onSelectPort = { port ->
          onSelectPort(port)
          onCloseRemoteControl()
        },
        onOpenSettings = {
          onCloseRemoteControl()
          onOpenSettings()
        },
        onDismiss = onCloseRemoteControl,
      )
    }

    // Settings Modal
    if (uiState.isSettingsOpen) {
      SmartTvSettingsModal(
        config = uiState.smartTvConfig,
        onSave = onSaveSettings,
        onResetPorts = onResetDefaultPorts,
        onDismiss = onCloseSettings,
      )
    }

    // Edit existing port or add new custom port Modal
    if (uiState.editingPort != null || uiState.isAddingCustomPort) {
      EditPortModal(
        port = uiState.editingPort,
        isNewPort = uiState.isAddingCustomPort,
        onSaveExisting = onSaveEditedPort,
        onAddNew = onAddCustomPort,
        onDismiss = {
          if (uiState.isAddingCustomPort) onCancelAddCustomPort() else onCancelEditPort()
        },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeaderSection(
  uiState: TvPortsUiState,
  isCompact: Boolean,
  onToggleQuickMenu: () -> Unit,
  onOpenRemoteControl: () -> Unit,
  onOpenSettings: () -> Unit,
  onStartAddCustomPort: () -> Unit,
  onOpenSystemPicker: () -> Unit,
  onRefreshHardware: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = FireAmber.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, FireAmber.copy(alpha = 0.5f)),
        ) {
          Icon(
            imageVector = Icons.Rounded.Tv,
            contentDescription = null,
            tint = FireAmber,
            modifier = Modifier.padding(10.dp).size(26.dp),
          )
        }
        Column {
          Text(
            text = stringResource(R.string.app_name),
            style =
              if (isCompact) MaterialTheme.typography.headlineMedium
              else MaterialTheme.typography.displaySmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              buildString {
                append(
                  if (uiState.hardwareStatus.isAmazonFireDevice) "Amazon Fire TV"
                  else if (uiState.hardwareStatus.isTvDevice) "Android TV"
                  else uiState.hardwareStatus.deviceModelLabel
                )
                if (uiState.hardwareStatus.discoveredTifInputsCount > 0) {
                  append(" • ${uiState.hardwareStatus.discoveredTifInputsCount} entradas TIF")
                }
                if (uiState.hardwareStatus.connectedUsbDevices.isNotEmpty()) {
                  append(" • USB conectado")
                }
              },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      AnimatedVisibility(visible = uiState.lastRemoteKeyLabel != null, enter = fadeIn(), exit = fadeOut()) {
        Surface(
          shape = RoundedCornerShape(50),
          color = FireAmber.copy(alpha = 0.2f),
          border = BorderStroke(1.dp, FireAmber),
          modifier = Modifier.testTag("remote_key_badge"),
        ) {
          Text(
            text = uiState.lastRemoteKeyLabel.orEmpty(),
            style = MaterialTheme.typography.labelMedium,
            color = FireAmber,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      TvActionChip(
        label = "Menu ≡ (3 Risquinhos)",
        icon = Icons.Rounded.Menu,
        accentColor = FireAmber,
        filled = true,
        testTag = "open_quick_menu_button",
        onClick = onToggleQuickMenu,
      )
      TvActionChip(
        label = "Controle Remoto",
        icon = Icons.Rounded.SettingsRemote,
        accentColor = CyanElectric,
        testTag = "open_remote_control_button",
        onClick = onOpenRemoteControl,
      )
      TvActionChip(
        label = "Nova Porta",
        icon = Icons.Rounded.Add,
        accentColor = CyanElectric,
        testTag = "add_port_button",
        onClick = onStartAddCustomPort,
      )
      TvActionChip(
        label = "Seletor da TV",
        icon = Icons.Rounded.Tv,
        accentColor = EmeraldSignal,
        testTag = "system_picker_button",
        onClick = onOpenSystemPicker,
      )
      TvActionChip(
        label = "Configurar TV",
        icon = Icons.Rounded.Settings,
        accentColor = CyanElectric,
        testTag = "settings_button",
        onClick = onOpenSettings,
      )
      TvActionChip(
        label = "Atualizar",
        icon = Icons.Rounded.Refresh,
        accentColor = TextSecondary,
        testTag = "refresh_hardware_button",
        onClick = onRefreshHardware,
      )
    }
  }
}

@Composable
private fun ActivePortHeroBanner(
  activePort: TvPort?,
  uiState: TvPortsUiState,
  onToggleQuickMenu: () -> Unit,
  onDismissFeedback: () -> Unit,
) {
  val port = activePort ?: return
  val accent = portAccentColor(port.portType)
  val (statusText, statusColor) = connectionBadge(port.connectionState)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface.copy(alpha = 0.88f),
      border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth().testTag("active_port_hero"),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(18.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.2f)),
          ) {
            if (uiState.isSwitching) {
              CircularProgressIndicator(
                color = accent,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(26.dp),
              )
            } else {
              Icon(
                imageVector = portIcon(port.portType),
                contentDescription = port.label,
                tint = accent,
                modifier = Modifier.size(28.dp),
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "PORTA ATIVA: ${port.label}",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
              )
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
              Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = statusColor,
              )
            }
            Text(
              text =
                buildString {
                  append(
                    if (uiState.smartTvConfig.menuBehavior == MenuButtonBehavior.OPEN_SELECTOR) {
                      "Pressione ≡ (3 risquinhos) no controle Fire Stick para abrir o seletor rápido"
                    } else {
                      "Modo troca direta ativo: pressione ≡ para alternar para a próxima porta"
                    }
                  )
                  if (uiState.smartTvConfig.brand != SmartTvBrand.AUTO_SYSTEM_ONLY &&
                    uiState.smartTvConfig.tvIp.isNotBlank()
                  ) {
                    append(" • Wi-Fi: ${uiState.smartTvConfig.tvIp}")
                  }
                },
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      }
    }

    AnimatedVisibility(visible = uiState.switchFeedback != null) {
      uiState.switchFeedback?.let { feedback ->
        FeedbackBanner(feedback = feedback, onDismiss = onDismissFeedback)
      }
    }
  }
}

@Composable
private fun FeedbackBanner(feedback: SwitchFeedback, onDismiss: () -> Unit) {
  val accent = if (feedback.isSuccess) EmeraldSignal else RoseAlert
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SlateElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
    modifier = Modifier.fillMaxWidth().testTag("switch_feedback_banner"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      Icon(
        imageVector = if (feedback.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
        contentDescription = null,
        tint = accent,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${feedback.portLabel} • ${feedback.methodUsed}",
          style = MaterialTheme.typography.labelLarge,
          color = accent,
        )
        Text(
          text = feedback.message,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )
      }
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("dismiss_feedback"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Fechar aviso",
          tint = TextSecondary,
        )
      }
    }
  }
}
