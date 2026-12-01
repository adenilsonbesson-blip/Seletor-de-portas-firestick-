package com.example.model

enum class PortType(val defaultTag: String) {
  HDMI("HDMI"),
  USB("USB"),
  TV_TUNER("TV"),
  AV("AV"),
  DISPLAY_PORT("DP"),
  CUSTOM("EXT"),
}

enum class ConnectionState {
  CONNECTED,
  STANDBY,
  DISCONNECTED,
  AVAILABLE,
}

enum class MenuButtonBehavior(val label: String, val description: String) {
  OPEN_SELECTOR(
    label = "Abrir Seletor de Portas",
    description = "Pressionar ≡ (3 risquinhos) abre o menu flutuante para escolher HDMI, USB ou TV.",
  ),
  CYCLE_NEXT_PORT(
    label = "Alternar Próxima Porta Direto",
    description = "Pressionar ≡ (3 risquinhos) pula imediatamente para a próxima porta ativa.",
  ),
}

enum class SmartTvBrand(val label: String, val defaultPort: Int, val hint: String) {
  AUTO_SYSTEM_ONLY(
    label = "Automático (Sistema TV / CEC)",
    defaultPort = 0,
    hint = "Usa as entradas nativas do Android TV / Fire TV e atalhos do sistema.",
  ),
  ROKU_TCL_PHILCO(
    label = "TCL / AOC / Philco / Roku TV (Wi-Fi)",
    defaultPort = 8060,
    hint = "Envia comando ECP direto pela rede na porta 8060 (ex: 192.168.1.50).",
  ),
  SONY_BRAVIA(
    label = "Sony Bravia (Wi-Fi IP)",
    defaultPort = 80,
    hint = "Usa a API AV Content na rede local (ative Controle Remoto via IP na TV).",
  ),
  PHILIPS_JOINTSPACE(
    label = "Philips Smart TV (JointSpace)",
    defaultPort = 1925,
    hint = "Envia comandos JointSpace pela porta 1925 na mesma rede Wi-Fi.",
  ),
  CUSTOM_WEBHOOK(
    label = "Webhook / Home Assistant / IR Bridge",
    defaultPort = 8123,
    hint = "Dispara a URL HTTP configurada para cada porta (ideal para Broadlink/ESPHome).",
  ),
}

data class TvPort(
  val id: String,
  val label: String,
  val subtitle: String,
  val portType: PortType,
  val portNumber: Int = 1,
  val systemInputId: String? = null,
  val hardwareLabel: String? = null,
  val connectionState: ConnectionState = ConnectionState.AVAILABLE,
  val customWebhookUrl: String = "",
  val isEnabled: Boolean = true,
)

data class SmartTvConfig(
  val brand: SmartTvBrand = SmartTvBrand.AUTO_SYSTEM_ONLY,
  val tvIp: String = "",
  val preSharedKey: String = "",
  val menuBehavior: MenuButtonBehavior = MenuButtonBehavior.OPEN_SELECTOR,
)

data class HardwareEnvironmentStatus(
  val isTvDevice: Boolean = false,
  val isAmazonFireDevice: Boolean = false,
  val deviceModelLabel: String = "",
  val discoveredTifInputsCount: Int = 0,
  val connectedUsbDevices: List<String> = emptyList(),
  val hasSystemInputPicker: Boolean = false,
)

enum class RemoteCommand(val label: String) {
  MENU_THREE_LINES("Menu ≡ (3 Risquinhos)"),
  PORT_PREV("Porta Anterior"),
  PORT_NEXT("Próxima Porta"),
  VOLUME_UP("Volume +"),
  VOLUME_DOWN("Volume -"),
  VOLUME_MUTE("Mudo"),
  MEDIA_REWIND("Retroceder <<"),
  MEDIA_PLAY_PAUSE("Play / Pause"),
  MEDIA_FAST_FORWARD("Avançar >>"),
  TV_POWER("Power TV"),
  TV_HOME("Início / Home"),
  TV_BACK("Voltar"),
  CHANNEL_UP("Canal +"),
  CHANNEL_DOWN("Canal -"),
}

data class SwitchFeedback(
  val portId: String,
  val portLabel: String,
  val methodUsed: String,
  val message: String,
  val isSuccess: Boolean,
  val timestampMs: Long = System.currentTimeMillis(),
)

data class TvPortsUiState(
  val ports: List<TvPort> = DefaultTvPorts.initial(),
  val activePortId: String = "hdmi_1",
  val smartTvConfig: SmartTvConfig = SmartTvConfig(),
  val hardwareStatus: HardwareEnvironmentStatus = HardwareEnvironmentStatus(),
  val isQuickMenuOpen: Boolean = false,
  val isSettingsOpen: Boolean = false,
  val isRemoteControlOpen: Boolean = false,
  val editingPort: TvPort? = null,
  val isAddingCustomPort: Boolean = false,
  val lastRemoteKeyLabel: String? = null,
  val volumePercent: Int = 50,
  val isMuted: Boolean = false,
  val switchFeedback: SwitchFeedback? = null,
  val isSwitching: Boolean = false,
) {
  val enabledPorts: List<TvPort>
    get() = ports.filter { it.isEnabled }

  val activePort: TvPort?
    get() = ports.firstOrNull { it.id == activePortId } ?: enabledPorts.firstOrNull()
}

object DefaultTvPorts {
  fun initial(): List<TvPort> =
    listOf(
      TvPort(
        id = "hdmi_1",
        label = "HDMI 1",
        subtitle = "Fire TV Stick • Principal",
        portType = PortType.HDMI,
        portNumber = 1,
        connectionState = ConnectionState.CONNECTED,
      ),
      TvPort(
        id = "hdmi_2",
        label = "HDMI 2",
        subtitle = "Console / Receptor / Soundbar",
        portType = PortType.HDMI,
        portNumber = 2,
        connectionState = ConnectionState.AVAILABLE,
      ),
      TvPort(
        id = "hdmi_3",
        label = "HDMI 3",
        subtitle = "Notebook / Media Player",
        portType = PortType.HDMI,
        portNumber = 3,
        connectionState = ConnectionState.AVAILABLE,
      ),
      TvPort(
        id = "usb_1",
        label = "USB",
        subtitle = "Pendrive & Mídia Externa",
        portType = PortType.USB,
        portNumber = 1,
        connectionState = ConnectionState.AVAILABLE,
      ),
      TvPort(
        id = "tv_tuner",
        label = "TV",
        subtitle = "Antena Digital / Canais ao Vivo",
        portType = PortType.TV_TUNER,
        portNumber = 1,
        connectionState = ConnectionState.AVAILABLE,
      ),
      TvPort(
        id = "av_1",
        label = "AV / Vídeo",
        subtitle = "Entrada Composta / RCA",
        portType = PortType.AV,
        portNumber = 1,
        connectionState = ConnectionState.AVAILABLE,
      ),
    )
}
