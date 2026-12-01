package com.example.ui

import android.app.Application
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TvPreferencesRepository
import com.example.hardware.DiscoveredSystemInput
import com.example.hardware.TvHardwareController
import com.example.model.ConnectionState
import com.example.model.DefaultTvPorts
import com.example.model.MenuButtonBehavior
import com.example.model.PortType
import com.example.model.RemoteCommand
import com.example.model.SmartTvConfig
import com.example.model.SwitchFeedback
import com.example.model.TvPort
import com.example.model.TvPortsUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TvPortsViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = TvPreferencesRepository(application.applicationContext)
  private val hardwareController = TvHardwareController(application.applicationContext)

  private val _uiState =
    MutableStateFlow(
      hardwareController.readAudioStatus().let { (vol, muted) ->
        TvPortsUiState(
          hardwareStatus = hardwareController.inspectEnvironment(),
          volumePercent = vol,
          isMuted = muted,
        )
      }
    )
  val uiState: StateFlow<TvPortsUiState> = _uiState.asStateFlow()

  private var keyBadgeJob: Job? = null

  init {
    viewModelScope.launch {
      combine(
          repository.customPortsFlow,
          repository.activePortIdFlow,
          repository.smartTvConfigFlow,
          hardwareController.observeSystemInputs(),
        ) { savedPorts, activeId, config, discoveredInputs ->
          val mergedPorts = mergeWithHardware(savedPorts, discoveredInputs)
          val env = hardwareController.inspectEnvironment()
          Quadruple(mergedPorts, activeId, config, env)
        }
        .collect { (mergedPorts, activeId, config, env) ->
          _uiState.update { current ->
            current.copy(
              ports = mergedPorts,
              activePortId = activeId,
              smartTvConfig = config,
              hardwareStatus = env,
            )
          }
        }
    }
  }

  private fun mergeWithHardware(
    savedPorts: List<TvPort>,
    discoveredInputs: List<DiscoveredSystemInput>,
  ): List<TvPort> {
    val usbNames = hardwareController.readConnectedUsbNames()
    val unmatchedInputs = discoveredInputs.toMutableList()

    val enriched =
      savedPorts.map { port ->
        val matched =
          when (port.portType) {
            PortType.HDMI -> {
              unmatchedInputs.firstOrNull { input ->
                input.portType == PortType.HDMI &&
                  (input.displayLabel.contains("${port.portNumber}") ||
                    input.inputId.contains("HDMI${port.portNumber}", ignoreCase = true))
              }
                ?: unmatchedInputs.firstOrNull { it.portType == PortType.HDMI }
            }
            PortType.TV_TUNER -> unmatchedInputs.firstOrNull { it.portType == PortType.TV_TUNER }
            PortType.AV -> unmatchedInputs.firstOrNull { it.portType == PortType.AV }
            PortType.USB -> unmatchedInputs.firstOrNull { it.portType == PortType.USB }
            else -> null
          }

        if (matched != null) {
          unmatchedInputs.remove(matched)
          port.copy(
            systemInputId = matched.inputId,
            hardwareLabel = matched.displayLabel,
            connectionState = matched.connectionState,
          )
        } else if (port.portType == PortType.USB && usbNames.isNotEmpty()) {
          port.copy(
            hardwareLabel = usbNames.joinToString(", "),
            connectionState = ConnectionState.CONNECTED,
          )
        } else {
          port
        }
      }

    // Append any extra real system TV inputs not already represented
    val extras =
      unmatchedInputs.mapIndexed { idx, input ->
        TvPort(
          id = "sys_${input.inputId.hashCode()}_$idx",
          label = input.displayLabel,
          subtitle = "Entrada detectada no sistema",
          portType = input.portType,
          portNumber = idx + 1,
          systemInputId = input.inputId,
          hardwareLabel = input.displayLabel,
          connectionState = input.connectionState,
        )
      }

    return enriched + extras
  }

  fun refreshHardware() {
    val env = hardwareController.inspectEnvironment()
    val discovered = hardwareController.readDiscoveredInputs()
    _uiState.update { current ->
      current.copy(
        hardwareStatus = env,
        ports = mergeWithHardware(current.ports.filterNot { it.id.startsWith("sys_") }, discovered),
      )
    }
  }

  /**
   * Handles all hardware key presses from the Amazon Fire TV Stick / Android TV remote.
   * Returns true if the key event was consumed, or false to let Compose handle D-pad/Back focus.
   */
  fun onHardwareKeyDown(keyCode: Int): Boolean {
    return when (keyCode) {
      KeyEvent.KEYCODE_MENU,
      KeyEvent.KEYCODE_TV_INPUT -> {
        val label =
          if (keyCode == KeyEvent.KEYCODE_MENU) {
            "≡ Menu (3 Risquinhos)"
          } else {
            "Tecla TV Input"
          }
        flashRemoteKeyLabel(label)
        onThreeLinesMenuPressed()
        true
      }
      KeyEvent.KEYCODE_SETTINGS -> {
        flashRemoteKeyLabel("⚙ Configurações")
        openSettings()
        true
      }
      KeyEvent.KEYCODE_INFO,
      KeyEvent.KEYCODE_GUIDE,
      KeyEvent.KEYCODE_HELP -> {
        flashRemoteKeyLabel("ⓘ Guia do Controle")
        _uiState.update {
          it.copy(
            isRemoteControlOpen = !it.isRemoteControlOpen,
            isQuickMenuOpen = false,
            isSettingsOpen = false,
          )
        }
        true
      }
      KeyEvent.KEYCODE_SEARCH -> {
        flashRemoteKeyLabel("🔍 Atualizar & Buscar")
        refreshHardware()
        _uiState.update { it.copy(isQuickMenuOpen = true) }
        true
      }
      KeyEvent.KEYCODE_CHANNEL_UP,
      KeyEvent.KEYCODE_PAGE_UP -> {
        flashRemoteKeyLabel("CH + • Próxima Porta")
        switchRelativePort(+1)
        true
      }
      KeyEvent.KEYCODE_CHANNEL_DOWN,
      KeyEvent.KEYCODE_PAGE_DOWN -> {
        flashRemoteKeyLabel("CH - • Porta Anterior")
        switchRelativePort(-1)
        true
      }
      KeyEvent.KEYCODE_VOLUME_UP -> {
        flashRemoteKeyLabel("🔊 Volume +")
        executeRemoteCommand(RemoteCommand.VOLUME_UP)
        true
      }
      KeyEvent.KEYCODE_VOLUME_DOWN -> {
        flashRemoteKeyLabel("🔉 Volume -")
        executeRemoteCommand(RemoteCommand.VOLUME_DOWN)
        true
      }
      KeyEvent.KEYCODE_VOLUME_MUTE -> {
        flashRemoteKeyLabel("🔇 Mudo")
        executeRemoteCommand(RemoteCommand.VOLUME_MUTE)
        true
      }
      KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
      KeyEvent.KEYCODE_MEDIA_PLAY,
      KeyEvent.KEYCODE_MEDIA_PAUSE -> {
        flashRemoteKeyLabel("▶⏸ Play / Pause")
        executeRemoteCommand(RemoteCommand.MEDIA_PLAY_PAUSE)
        true
      }
      KeyEvent.KEYCODE_MEDIA_REWIND,
      KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
        if (_uiState.value.isQuickMenuOpen) {
          flashRemoteKeyLabel("⏪ Porta Anterior")
          switchRelativePort(-1)
        } else {
          flashRemoteKeyLabel("⏪ Retroceder")
          executeRemoteCommand(RemoteCommand.MEDIA_REWIND)
        }
        true
      }
      KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
      KeyEvent.KEYCODE_MEDIA_NEXT -> {
        if (_uiState.value.isQuickMenuOpen) {
          flashRemoteKeyLabel("⏩ Próxima Porta")
          switchRelativePort(+1)
        } else {
          flashRemoteKeyLabel("⏩ Avançar")
          executeRemoteCommand(RemoteCommand.MEDIA_FAST_FORWARD)
        }
        true
      }
      KeyEvent.KEYCODE_MEDIA_STOP -> {
        flashRemoteKeyLabel("⏹ Parar Mídia")
        executeRemoteCommand(RemoteCommand.MEDIA_PLAY_PAUSE)
        true
      }
      KeyEvent.KEYCODE_TV_POWER -> {
        flashRemoteKeyLabel("⏻ Power TV")
        executeRemoteCommand(RemoteCommand.TV_POWER)
        true
      }
      in KeyEvent.KEYCODE_1..KeyEvent.KEYCODE_9 -> {
        val index = keyCode - KeyEvent.KEYCODE_1
        flashRemoteKeyLabel("Tecla ${index + 1}")
        selectPortByIndex(index)
        true
      }
      in KeyEvent.KEYCODE_NUMPAD_1..KeyEvent.KEYCODE_NUMPAD_9 -> {
        val index = keyCode - KeyEvent.KEYCODE_NUMPAD_1
        flashRemoteKeyLabel("Tecla ${index + 1}")
        selectPortByIndex(index)
        true
      }
      KeyEvent.KEYCODE_DPAD_UP -> {
        flashRemoteKeyLabel("▲ Seta Cima")
        false
      }
      KeyEvent.KEYCODE_DPAD_DOWN -> {
        flashRemoteKeyLabel("▼ Seta Baixo")
        false
      }
      KeyEvent.KEYCODE_DPAD_LEFT -> {
        flashRemoteKeyLabel("◀ Seta Esquerda")
        false
      }
      KeyEvent.KEYCODE_DPAD_RIGHT -> {
        flashRemoteKeyLabel("▶ Seta Direita")
        false
      }
      KeyEvent.KEYCODE_DPAD_CENTER,
      KeyEvent.KEYCODE_ENTER,
      KeyEvent.KEYCODE_NUMPAD_ENTER -> {
        flashRemoteKeyLabel("⏺ OK / Selecionar")
        false
      }
      KeyEvent.KEYCODE_BACK -> {
        flashRemoteKeyLabel("↩ Voltar")
        false
      }
      else -> false
    }
  }

  fun openRemoteControl() {
    _uiState.update {
      it.copy(
        isRemoteControlOpen = true,
        isQuickMenuOpen = false,
        isSettingsOpen = false,
      )
    }
  }

  fun closeRemoteControl() {
    _uiState.update { it.copy(isRemoteControlOpen = false) }
  }

  fun executeRemoteCommand(command: RemoteCommand) {
    when (command) {
      RemoteCommand.MENU_THREE_LINES -> {
        _uiState.update { it.copy(isRemoteControlOpen = false) }
        onThreeLinesMenuPressed()
      }
      RemoteCommand.PORT_PREV -> switchRelativePort(-1)
      RemoteCommand.PORT_NEXT -> switchRelativePort(+1)
      RemoteCommand.TV_BACK -> {
        val current = _uiState.value
        if (current.isQuickMenuOpen || current.isSettingsOpen || current.isRemoteControlOpen) {
          _uiState.update {
            it.copy(
              isQuickMenuOpen = false,
              isSettingsOpen = false,
              isRemoteControlOpen = false,
            )
          }
        } else {
          dispatchRemoteToHardware(command)
        }
      }
      else -> dispatchRemoteToHardware(command)
    }
  }

  private fun dispatchRemoteToHardware(command: RemoteCommand) {
    viewModelScope.launch {
      val current = _uiState.value
      val feedback =
        hardwareController.executeRemoteCommand(
          command = command,
          config = current.smartTvConfig,
          activePortId = current.activePortId,
        )
      val (vol, muted) = hardwareController.readAudioStatus()
      _uiState.update {
        it.copy(
          volumePercent = vol,
          isMuted = muted,
          switchFeedback = feedback,
        )
      }
    }
  }

  private fun switchRelativePort(delta: Int) {
    val current = _uiState.value
    val enabled = current.enabledPorts
    if (enabled.isEmpty()) return
    val currentIdx = enabled.indexOfFirst { it.id == current.activePortId }.coerceAtLeast(0)
    val nextIdx = ((currentIdx + delta) % enabled.size + enabled.size) % enabled.size
    selectPort(enabled[nextIdx], closeMenu = false)
  }

  private fun selectPortByIndex(index: Int) {
    val enabled = _uiState.value.enabledPorts
    if (index in enabled.indices) {
      selectPort(enabled[index], closeMenu = true)
    }
  }

  fun onThreeLinesMenuPressed() {
    val current = _uiState.value
    if (current.isSettingsOpen || current.editingPort != null || current.isAddingCustomPort) {
      _uiState.update {
        it.copy(
          isSettingsOpen = false,
          editingPort = null,
          isAddingCustomPort = false,
          isQuickMenuOpen = true,
        )
      }
      return
    }

    when (current.smartTvConfig.menuBehavior) {
      MenuButtonBehavior.OPEN_SELECTOR -> {
        _uiState.update { it.copy(isQuickMenuOpen = !it.isQuickMenuOpen) }
      }
      MenuButtonBehavior.CYCLE_NEXT_PORT -> {
        val enabled = current.enabledPorts
        if (enabled.isNotEmpty()) {
          val currentIdx = enabled.indexOfFirst { it.id == current.activePortId }
          val nextPort = enabled[(currentIdx + 1) % enabled.size]
          selectPort(nextPort, closeMenu = false)
        }
      }
    }
  }

  fun setQuickMenuOpen(open: Boolean) {
    _uiState.update { it.copy(isQuickMenuOpen = open) }
  }

  fun selectPort(port: TvPort, closeMenu: Boolean = true) {
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          activePortId = port.id,
          isSwitching = true,
          isQuickMenuOpen = if (closeMenu) false else it.isQuickMenuOpen,
        )
      }
      repository.saveActivePortId(port.id)
      val feedback = hardwareController.switchToPort(port, _uiState.value.smartTvConfig)
      _uiState.update {
        it.copy(
          isSwitching = false,
          switchFeedback = feedback,
        )
      }
    }
  }

  fun openSystemInputPicker() {
    val opened = hardwareController.openSystemInputPicker()
    _uiState.update {
      it.copy(
        isQuickMenuOpen = false,
        switchFeedback =
          SwitchFeedback(
            portId = it.activePortId,
            portLabel = "Seletor do Sistema",
            methodUsed = "Android TV / Fire OS",
            message =
              if (opened) {
                "Abrindo seletor nativo de entradas da TV."
              } else {
                "Seletor nativo de entradas não disponível neste dispositivo (comum em Fire Stick conectado a TV externa)."
              },
            isSuccess = opened,
          ),
      )
    }
  }

  fun dismissFeedback() {
    _uiState.update { it.copy(switchFeedback = null) }
  }

  fun openSettings() {
    _uiState.update { it.copy(isSettingsOpen = true, isQuickMenuOpen = false) }
  }

  fun closeSettings() {
    _uiState.update { it.copy(isSettingsOpen = false) }
  }

  fun saveSmartTvConfig(config: SmartTvConfig) {
    viewModelScope.launch {
      repository.saveSmartTvConfig(config)
      _uiState.update {
        it.copy(
          smartTvConfig = config,
          isSettingsOpen = false,
          switchFeedback =
            SwitchFeedback(
              portId = it.activePortId,
              portLabel = "Configurações",
              methodUsed = "Preferências Salvas",
              message = "Configuração da TV e da tecla ≡ (3 risquinhos) atualizada.",
              isSuccess = true,
            ),
        )
      }
    }
  }

  fun startEditPort(port: TvPort) {
    _uiState.update { it.copy(editingPort = port, isQuickMenuOpen = false) }
  }

  fun cancelEditPort() {
    _uiState.update { it.copy(editingPort = null) }
  }

  fun saveEditedPort(updated: TvPort) {
    viewModelScope.launch {
      val updatedList =
        _uiState.value.ports
          .filterNot { it.id.startsWith("sys_") }
          .map { if (it.id == updated.id) updated else it }
      repository.savePorts(updatedList)
      _uiState.update { it.copy(editingPort = null) }
    }
  }

  fun startAddCustomPort() {
    _uiState.update { it.copy(isAddingCustomPort = true, isQuickMenuOpen = false) }
  }

  fun cancelAddCustomPort() {
    _uiState.update { it.copy(isAddingCustomPort = false) }
  }

  fun addCustomPort(label: String, subtitle: String, type: PortType, number: Int, webhook: String) {
    viewModelScope.launch {
      val newPort =
        TvPort(
          id = "custom_${System.currentTimeMillis()}",
          label = label.trim().ifBlank { type.defaultTag },
          subtitle = subtitle.trim().ifBlank { "Entrada personalizada" },
          portType = type,
          portNumber = number.coerceAtLeast(1),
          customWebhookUrl = webhook.trim(),
          connectionState = ConnectionState.AVAILABLE,
          isEnabled = true,
        )
      val basePorts = _uiState.value.ports.filterNot { it.id.startsWith("sys_") }
      repository.savePorts(basePorts + newPort)
      _uiState.update { it.copy(isAddingCustomPort = false) }
    }
  }

  fun resetDefaultPorts() {
    viewModelScope.launch {
      repository.savePorts(DefaultTvPorts.initial())
    }
  }

  private fun flashRemoteKeyLabel(label: String) {
    keyBadgeJob?.cancel()
    _uiState.update { it.copy(lastRemoteKeyLabel = label) }
    keyBadgeJob =
      viewModelScope.launch {
        delay(2600)
        _uiState.update { it.copy(lastRemoteKeyLabel = null) }
      }
  }

  private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
