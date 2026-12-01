package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.RemoteCommand
import com.example.model.TvPort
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
fun RemoteControlModal(
  ports: List<TvPort>,
  activePortId: String,
  volumePercent: Int,
  isMuted: Boolean,
  lastRemoteKeyLabel: String?,
  onRemoteCommand: (RemoteCommand) -> Unit,
  onSelectPort: (TvPort) -> Unit,
  onOpenSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler { onDismiss() }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(ObsidianDeep.copy(alpha = 0.84f))
        .padding(18.dp)
        .testTag("remote_control_modal"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, CyanElectric.copy(alpha = 0.45f)),
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(22.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Controle Remoto Completo",
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
            )
            Text(
              text =
                lastRemoteKeyLabel?.let { "Última tecla detectada: $it" }
                  ?: "Todas as teclas do controle Fire Stick estão ativas",
              style = MaterialTheme.typography.bodyMedium,
              color = if (lastRemoteKeyLabel != null) FireAmber else TextSecondary,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("close_remote_modal"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Fechar controle remoto",
              tint = TextSecondary,
            )
          }
        }

        HorizontalDivider(color = BorderSubtle)

        // Power, Home, Back, 3-Lines Menu, Settings
        Text(
          text = "Sistema & Navegação",
          style = MaterialTheme.typography.titleMedium,
          color = FireAmber,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          TvActionChip(
            label = "Power TV",
            icon = Icons.Rounded.PowerSettingsNew,
            accentColor = RoseAlert,
            testTag = "rc_power",
            onClick = { onRemoteCommand(RemoteCommand.TV_POWER) },
          )
          TvActionChip(
            label = "≡ Menu (3 Risquinhos)",
            icon = Icons.Rounded.Menu,
            accentColor = FireAmber,
            filled = true,
            testTag = "rc_menu",
            onClick = { onRemoteCommand(RemoteCommand.MENU_THREE_LINES) },
          )
          TvActionChip(
            label = "Voltar",
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            accentColor = CyanElectric,
            testTag = "rc_back",
            onClick = { onRemoteCommand(RemoteCommand.TV_BACK) },
          )
          TvActionChip(
            label = "Início TV",
            icon = Icons.Rounded.Home,
            accentColor = CyanElectric,
            testTag = "rc_home",
            onClick = { onRemoteCommand(RemoteCommand.TV_HOME) },
          )
          TvActionChip(
            label = "Configurar",
            icon = Icons.Rounded.Settings,
            accentColor = TextSecondary,
            testTag = "rc_settings",
            onClick = onOpenSettings,
          )
        }

        // Port stepping + Channel +/-
        Text(
          text = "Troca de Portas & Canais",
          style = MaterialTheme.typography.titleMedium,
          color = CyanElectric,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          TvActionChip(
            label = "Porta Anterior",
            icon = Icons.Rounded.SkipPrevious,
            accentColor = CyanElectric,
            testTag = "rc_port_prev",
            onClick = { onRemoteCommand(RemoteCommand.PORT_PREV) },
          )
          TvActionChip(
            label = "Próxima Porta",
            icon = Icons.Rounded.SkipNext,
            accentColor = CyanElectric,
            testTag = "rc_port_next",
            onClick = { onRemoteCommand(RemoteCommand.PORT_NEXT) },
          )
          TvActionChip(
            label = "Canal +",
            icon = Icons.Rounded.KeyboardArrowUp,
            accentColor = EmeraldSignal,
            testTag = "rc_ch_up",
            onClick = { onRemoteCommand(RemoteCommand.CHANNEL_UP) },
          )
          TvActionChip(
            label = "Canal -",
            icon = Icons.Rounded.KeyboardArrowDown,
            accentColor = EmeraldSignal,
            testTag = "rc_ch_down",
            onClick = { onRemoteCommand(RemoteCommand.CHANNEL_DOWN) },
          )
        }

        // Volume & Media Playback
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Volume & Reprodução de Mídia",
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldSignal,
          )
          Text(
            text = if (isMuted) "Mudo ativo" else "Volume: $volumePercent%",
            style = MaterialTheme.typography.labelMedium,
            color = if (isMuted) RoseAlert else EmeraldSignal,
          )
        }
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          TvActionChip(
            label = "Vol +",
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            accentColor = EmeraldSignal,
            testTag = "rc_vol_up",
            onClick = { onRemoteCommand(RemoteCommand.VOLUME_UP) },
          )
          TvActionChip(
            label = "Vol -",
            icon = Icons.Rounded.VolumeDown,
            accentColor = EmeraldSignal,
            testTag = "rc_vol_down",
            onClick = { onRemoteCommand(RemoteCommand.VOLUME_DOWN) },
          )
          TvActionChip(
            label = "Mudo",
            icon = Icons.AutoMirrored.Rounded.VolumeOff,
            accentColor = RoseAlert,
            filled = isMuted,
            testTag = "rc_mute",
            onClick = { onRemoteCommand(RemoteCommand.VOLUME_MUTE) },
          )
          TvActionChip(
            label = "<< Retroceder",
            icon = Icons.Rounded.FastRewind,
            accentColor = FireAmber,
            testTag = "rc_rewind",
            onClick = { onRemoteCommand(RemoteCommand.MEDIA_REWIND) },
          )
          TvActionChip(
            label = "▶⏸ Play/Pause",
            icon = Icons.Rounded.PlayArrow,
            accentColor = FireAmber,
            testTag = "rc_play_pause",
            onClick = { onRemoteCommand(RemoteCommand.MEDIA_PLAY_PAUSE) },
          )
          TvActionChip(
            label = "Avançar >>",
            icon = Icons.Rounded.FastForward,
            accentColor = FireAmber,
            testTag = "rc_fast_forward",
            onClick = { onRemoteCommand(RemoteCommand.MEDIA_FAST_FORWARD) },
          )
        }

        // Direct numeric shortcuts 1..N
        Text(
          text = "Atalhos Numéricos Diretos (Teclas 1 a ${ports.size.coerceAtMost(9)})",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          ports.take(9).forEachIndexed { index, port ->
            TvActionChip(
              label = "${index + 1} • ${port.label}",
              icon = portIcon(port.portType),
              accentColor = portAccentColor(port.portType),
              filled = port.id == activePortId,
              testTag = "rc_num_${index + 1}",
              onClick = { onSelectPort(port) },
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(SlateElevated.copy(alpha = 0.7f))
              .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
              .padding(14.dp)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Mapa das Teclas Físicas do Controle Fire Stick:",
              style = MaterialTheme.typography.labelLarge,
              color = CyanElectric,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                "• Setas + OK: Navega e ativa a porta selecionada\n" +
                  "• ≡ (3 risquinhos) / TV Input: Abre ou alterna o Seletor de Portas\n" +
                  "• CH+ / CH- (ou << / >> no menu): Avança ou volta entre as portas\n" +
                  "• Vol+ / Vol- / Mudo / ▶⏸: Controla áudio e mídia do sistema e Smart TV\n" +
                  "• Teclas 1–9 / Info / Config: Acesso direto às portas, guia e ajustes",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
        }
      }
    }
  }
}
