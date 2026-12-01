package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.MenuButtonBehavior
import com.example.model.PortType
import com.example.model.SmartTvBrand
import com.example.model.SmartTvConfig
import com.example.model.TvPort
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.FireAmber
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateFocus
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SmartTvSettingsModal(
  config: SmartTvConfig,
  onSave: (SmartTvConfig) -> Unit,
  onResetPorts: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler { onDismiss() }

  var selectedBrand by remember(config) { mutableStateOf(config.brand) }
  var tvIp by remember(config) { mutableStateOf(config.tvIp) }
  var psk by remember(config) { mutableStateOf(config.preSharedKey) }
  var menuBehavior by remember(config) { mutableStateOf(config.menuBehavior) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(ObsidianDeep.copy(alpha = 0.82f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, BorderSubtle),
      modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Text(
              text = "Configurar TV & Controle ≡",
              style = MaterialTheme.typography.headlineMedium,
              color = TextPrimary,
            )
            Text(
              text = "Personalize a tecla de 3 risquinhos e o controle por Wi-Fi",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("close_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Fechar configurações",
              tint = TextSecondary,
            )
          }
        }

        HorizontalDivider(color = BorderSubtle)

        Text(
          text = "Comportamento da tecla ≡ (3 risquinhos)",
          style = MaterialTheme.typography.titleMedium,
          color = FireAmber,
        )

        MenuButtonBehavior.entries.forEach { behavior ->
          SelectableOptionRow(
            title = behavior.label,
            subtitle = behavior.description,
            selected = menuBehavior == behavior,
            accentColor = FireAmber,
            testTag = "behavior_${behavior.name}",
            onClick = { menuBehavior = behavior },
          )
        }

        HorizontalDivider(color = BorderSubtle)

        Text(
          text = "Modo de troca na Smart TV (Fire Stick -> TV)",
          style = MaterialTheme.typography.titleMedium,
          color = CyanElectric,
        )

        SmartTvBrand.entries.forEach { brand ->
          SelectableOptionRow(
            title = brand.label,
            subtitle = brand.hint,
            selected = selectedBrand == brand,
            accentColor = CyanElectric,
            testTag = "brand_${brand.name}",
            onClick = { selectedBrand = brand },
          )
        }

        if (selectedBrand != SmartTvBrand.AUTO_SYSTEM_ONLY &&
          selectedBrand != SmartTvBrand.CUSTOM_WEBHOOK
        ) {
          OutlinedTextField(
            value = tvIp,
            onValueChange = { tvIp = it },
            label = { Text("IP da Smart TV na rede Wi-Fi") },
            placeholder = { Text("Ex: 192.168.1.50") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("tv_ip_input"),
          )
        }

        if (selectedBrand == SmartTvBrand.SONY_BRAVIA) {
          OutlinedTextField(
            value = psk,
            onValueChange = { psk = it },
            label = { Text("Chave Pré-Compartilhada (PSK - opcional)") },
            placeholder = { Text("Ex: 0000") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("tv_psk_input"),
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedButton(
            onClick = onResetPorts,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("reset_ports"),
          ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("Restaurar Portas")
          }

          Button(
            onClick = {
              onSave(
                SmartTvConfig(
                  brand = selectedBrand,
                  tvIp = tvIp,
                  preSharedKey = psk,
                  menuBehavior = menuBehavior,
                )
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyanElectric),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("save_settings"),
          ) {
            Icon(Icons.Rounded.Check, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("Salvar", color = ObsidianDeep)
          }
        }
      }
    }
  }
}

@Composable
fun EditPortModal(
  port: TvPort?,
  isNewPort: Boolean,
  onSaveExisting: (TvPort) -> Unit,
  onAddNew: (label: String, subtitle: String, type: PortType, number: Int, webhook: String) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler { onDismiss() }

  var label by remember(port, isNewPort) { mutableStateOf(port?.label ?: "HDMI 4") }
  var subtitle by remember(port, isNewPort) { mutableStateOf(port?.subtitle ?: "Dispositivo externo") }
  var portType by remember(port, isNewPort) { mutableStateOf(port?.portType ?: PortType.HDMI) }
  var portNumber by remember(port, isNewPort) { mutableIntStateOf(port?.portNumber ?: 4) }
  var webhook by remember(port, isNewPort) { mutableStateOf(port?.customWebhookUrl ?: "") }
  var isEnabled by remember(port, isNewPort) { mutableStateOf(port?.isEnabled ?: true) }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(ObsidianDeep.copy(alpha = 0.82f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, BorderSubtle),
      modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = if (isNewPort) "Adicionar Nova Porta" else "Editar ${port?.label.orEmpty()}",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("close_port_editor"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Fechar", tint = TextSecondary)
          }
        }

        if (isNewPort) {
          Text(
            text = "Tipo da entrada",
            style = MaterialTheme.typography.titleMedium,
            color = CyanElectric,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            listOf(PortType.HDMI, PortType.USB, PortType.TV_TUNER, PortType.AV).forEach { type ->
              TvActionChip(
                label = type.defaultTag,
                icon = portIcon(type),
                filled = portType == type,
                accentColor = portAccentColor(type),
                testTag = "new_port_type_${type.name}",
                onClick = {
                  portType = type
                  if (label.startsWith("HDMI") || label in listOf("USB", "TV", "AV")) {
                    label =
                      when (type) {
                        PortType.HDMI -> "HDMI $portNumber"
                        PortType.USB -> "USB $portNumber"
                        PortType.TV_TUNER -> "TV"
                        PortType.AV -> "AV"
                        else -> type.defaultTag
                      }
                  }
                },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        OutlinedTextField(
          value = label,
          onValueChange = { label = it },
          label = { Text("Nome da porta") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("port_label_input"),
        )

        OutlinedTextField(
          value = subtitle,
          onValueChange = { subtitle = it },
          label = { Text("Descrição / Aparelho conectado") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("port_subtitle_input"),
        )

        OutlinedTextField(
          value = portNumber.toString(),
          onValueChange = { value ->
            portNumber = value.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 9) ?: 1
          },
          label = { Text("Número da porta (ex: 1, 2, 3)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("port_number_input"),
        )

        OutlinedTextField(
          value = webhook,
          onValueChange = { webhook = it },
          label = { Text("URL Webhook opcional (Home Assistant / IR)") },
          placeholder = { Text("http://192.168.1.10:8123/api/webhook/hdmi2") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("port_webhook_input"),
        )

        if (!isNewPort) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Exibir esta porta no seletor rápido",
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
            )
            Switch(
              checked = isEnabled,
              onCheckedChange = { isEnabled = it },
              modifier = Modifier.testTag("port_enabled_switch"),
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
          onClick = {
            if (isNewPort) {
              onAddNew(label, subtitle, portType, portNumber, webhook)
            } else if (port != null) {
              onSaveExisting(
                port.copy(
                  label = label.trim().ifBlank { port.label },
                  subtitle = subtitle.trim(),
                  portNumber = portNumber,
                  customWebhookUrl = webhook.trim(),
                  isEnabled = isEnabled,
                )
              )
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyanElectric),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("save_port_button"),
        ) {
          Icon(
            imageVector = if (isNewPort) Icons.Rounded.Add else Icons.Rounded.Check,
            contentDescription = null,
            tint = ObsidianDeep,
          )
          Spacer(modifier = Modifier.padding(horizontal = 4.dp))
          Text(
            text = if (isNewPort) "Adicionar Porta" else "Salvar Alterações",
            color = ObsidianDeep,
          )
        }
      }
    }
  }
}

@Composable
private fun SelectableOptionRow(
  title: String,
  subtitle: String,
  selected: Boolean,
  accentColor: androidx.compose.ui.graphics.Color,
  testTag: String,
  onClick: () -> Unit,
) {
  var isFocused by remember { mutableStateOf(false) }
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(
          when {
            isFocused -> SlateFocus
            selected -> accentColor.copy(alpha = 0.14f)
            else -> SlateElevated.copy(alpha = 0.6f)
          }
        )
        .border(
          width = if (isFocused) 2.dp else 1.dp,
          color = if (isFocused || selected) accentColor else BorderSubtle,
          shape = RoundedCornerShape(14.dp),
        )
        .onFocusChanged { isFocused = it.isFocused }
        .focusable()
        .clickable(onClick = onClick)
        .testTag(testTag)
        .padding(14.dp),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
      Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
    if (selected) {
      Icon(
        imageVector = Icons.Rounded.Check,
        contentDescription = "Selecionado",
        tint = accentColor,
      )
    }
  }
}
