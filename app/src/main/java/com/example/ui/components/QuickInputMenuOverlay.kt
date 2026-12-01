package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.TvPort
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.FireAmber
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateFocus
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun QuickInputMenuOverlay(
  visible: Boolean,
  ports: List<TvPort>,
  activePortId: String,
  onSelectPort: (TvPort) -> Unit,
  onOpenSystemPicker: () -> Unit,
  onOpenSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 2 }),
    exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it / 2 }),
  ) {
    BackHandler(enabled = visible) { onDismiss() }

    val focusRequesters = remember(ports.size) { List(ports.size.coerceAtLeast(1)) { FocusRequester() } }
    val initialIndex =
      remember(ports, activePortId) {
        ports.indexOfFirst { it.id == activePortId }.coerceAtLeast(0)
      }

    LaunchedEffect(visible, ports.size) {
      if (visible && ports.isNotEmpty()) {
        runCatching { focusRequesters[initialIndex.coerceIn(0, ports.lastIndex)].requestFocus() }
      }
    }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(ObsidianDeep.copy(alpha = 0.72f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("quick_menu_overlay"),
      contentAlignment = Alignment.CenterEnd,
    ) {
      Surface(
        shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp),
        color = MidnightSurface.copy(alpha = 0.97f),
        border = BorderStroke(1.5.dp, CyanElectric.copy(alpha = 0.4f)),
        modifier =
          Modifier.fillMaxHeight()
            .widthIn(min = 300.dp, max = 440.dp)
            .fillMaxWidth(0.9f)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            )
            .padding(24.dp),
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          // Header with 3-lines icon badge
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FireAmber.copy(alpha = 0.18f))
                    .border(1.dp, FireAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Menu,
                  contentDescription = "Tecla 3 risquinhos",
                  tint = FireAmber,
                )
              }
              Column {
                Text(
                  text = "Entradas da TV",
                  style = MaterialTheme.typography.titleLarge,
                  color = TextPrimary,
                )
                Text(
                  text = "Setas ↑↓ e OK para trocar",
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                )
              }
            }

            IconButton(
              onClick = onDismiss,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("close_quick_menu"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Fechar seletor",
                tint = TextSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          HorizontalDivider(color = BorderSubtle)
          Spacer(modifier = Modifier.height(12.dp))

          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            itemsIndexed(ports, key = { _, p -> p.id }) { index, port ->
              val isActive = port.id == activePortId
              val requester = focusRequesters.getOrNull(index)
              QuickMenuPortRow(
                port = port,
                isActive = isActive,
                onClick = { onSelectPort(port) },
                modifier =
                  if (requester != null) Modifier.focusRequester(requester) else Modifier,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = BorderSubtle)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            TvActionChip(
              label = "Seletor TV",
              icon = Icons.Rounded.Tv,
              accentColor = CyanElectric,
              testTag = "quick_menu_system_picker",
              onClick = onOpenSystemPicker,
              modifier = Modifier.weight(1f),
            )
            TvActionChip(
              label = "Configurar",
              icon = Icons.Rounded.Settings,
              accentColor = FireAmber,
              testTag = "quick_menu_settings",
              onClick = onOpenSettings,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickMenuPortRow(
  port: TvPort,
  isActive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val accent = portAccentColor(port.portType)
  val bgColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> SlateFocus
          isActive -> accent.copy(alpha = 0.14f)
          else -> SlateElevated.copy(alpha = 0.65f)
        },
      label = "quickRowBg",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        when {
          isFocused -> accent
          isActive -> accent.copy(alpha = 0.6f)
          else -> BorderSubtle
        },
      label = "quickRowBorder",
    )
  val (statusLabel, statusColor) = connectionBadge(port.connectionState)

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(bgColor)
        .border(if (isFocused) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
        .onFocusChanged { isFocused = it.isFocused }
        .focusable()
        .clickable(onClick = onClick)
        .testTag("quick_menu_item_${port.id}")
        .padding(horizontal = 16.dp, vertical = 14.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(42.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(accent.copy(alpha = 0.18f)),
    ) {
      Icon(
        imageVector = portIcon(port.portType),
        contentDescription = port.label,
        tint = accent,
        modifier = Modifier.size(22.dp),
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = port.label,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(statusColor))
        Text(
          text = "${port.hardwareLabel ?: port.subtitle} • $statusLabel",
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    if (isActive) {
      Icon(
        imageVector = Icons.Rounded.CheckCircle,
        contentDescription = "Porta atual",
        tint = EmeraldSignal,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}
