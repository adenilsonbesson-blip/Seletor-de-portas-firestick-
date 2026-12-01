package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Input
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ConnectionState
import com.example.model.PortType
import com.example.model.TvPort
import com.example.ui.theme.AmberStandby
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.FireAmber
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateFocus
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun portIcon(type: PortType): ImageVector {
  return when (type) {
    PortType.HDMI -> Icons.Rounded.SettingsInputHdmi
    PortType.USB -> Icons.Rounded.Usb
    PortType.TV_TUNER -> Icons.Rounded.LiveTv
    PortType.AV -> Icons.Rounded.SettingsInputComponent
    PortType.DISPLAY_PORT -> Icons.Rounded.DesktopWindows
    PortType.CUSTOM -> Icons.Rounded.Input
  }
}

fun portAccentColor(type: PortType): Color {
  return when (type) {
    PortType.HDMI -> CyanElectric
    PortType.USB -> FireAmber
    PortType.TV_TUNER -> EmeraldSignal
    PortType.AV -> AmberStandby
    PortType.DISPLAY_PORT -> CyanElectric
    PortType.CUSTOM -> FireAmber
  }
}

fun connectionBadge(state: ConnectionState): Pair<String, Color> {
  return when (state) {
    ConnectionState.CONNECTED -> "Conectado" to EmeraldSignal
    ConnectionState.STANDBY -> "Em espera" to AmberStandby
    ConnectionState.DISCONNECTED -> "Sem sinal" to RoseAlert
    ConnectionState.AVAILABLE -> "Disponível" to TextSecondary
  }
}

@Composable
fun TvActionChip(
  label: String,
  icon: ImageVector,
  accentColor: Color = CyanElectric,
  filled: Boolean = false,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.05f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "chipScale",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> accentColor
          filled -> accentColor.copy(alpha = 0.65f)
          else -> BorderSubtle
        },
      label = "chipBorder",
    )
  val bgColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> SlateFocus
          filled -> accentColor.copy(alpha = 0.18f)
          else -> SlateElevated
        },
      label = "chipBg",
    )

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bgColor,
    border = BorderStroke(if (isFocused) 2.dp else 1.dp, borderColor),
    modifier =
      modifier
        .scale(scale)
        .defaultMinSize(minHeight = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .focusable()
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isFocused || filled) accentColor else TextPrimary,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun TvPortCard(
  port: TvPort,
  isActive: Boolean,
  onSelect: () -> Unit,
  onEdit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = portAccentColor(port.portType)
  val scale by
    animateFloatAsState(
      targetValue = if (isFocused) 1.035f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "portCardScale",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> accent
          isActive -> accent.copy(alpha = 0.85f)
          else -> BorderSubtle
        },
      label = "portCardBorder",
    )
  val bgBrush =
    if (isFocused || isActive) {
      Brush.linearGradient(
        colors = listOf(SlateFocus, accent.copy(alpha = if (isFocused) 0.22f else 0.12f))
      )
    } else {
      Brush.linearGradient(colors = listOf(MidnightSurface, SlateElevated.copy(alpha = 0.6f)))
    }

  val (statusLabel, statusColor) = connectionBadge(port.connectionState)

  Box(
    modifier =
      modifier
        .scale(scale)
        .clip(RoundedCornerShape(20.dp))
        .background(bgBrush)
        .border(
          width = if (isFocused) 2.5.dp else if (isActive) 1.5.dp else 1.dp,
          color = borderColor,
          shape = RoundedCornerShape(20.dp),
        )
        .onFocusChanged { isFocused = it.isFocused }
        .focusable()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = androidx.compose.material3.ripple(color = accent),
          onClick = onSelect,
        )
        .testTag("port_card_${port.id}")
        .padding(18.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = if (isFocused || isActive) 0.25f else 0.14f)),
          ) {
            Icon(
              imageVector = portIcon(port.portType),
              contentDescription = port.label,
              tint = accent,
              modifier = Modifier.size(24.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ObsidianDeep.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
          ) {
            Text(
              text = port.portType.defaultTag,
              style = MaterialTheme.typography.labelMedium,
              color = accent,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (isActive) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Porta ativa",
              tint = EmeraldSignal,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
          }
          IconButton(
            onClick = onEdit,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("edit_port_${port.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = "Editar ${port.label}",
              tint = TextSecondary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = port.label,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = port.hardwareLabel ?: port.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelMedium,
            color = statusColor,
          )
        }

        if (isFocused || isActive) {
          Text(
            text = if (isActive) "ATIVA" else "SELECIONAR",
            style = MaterialTheme.typography.labelMedium,
            color = if (isFocused) accent else EmeraldSignal,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
