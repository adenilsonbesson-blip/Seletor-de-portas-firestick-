package com.example.hardware

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.usb.UsbManager
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.os.Build
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import com.example.model.ConnectionState
import com.example.model.HardwareEnvironmentStatus
import com.example.model.PortType
import com.example.model.SmartTvBrand
import com.example.model.SmartTvConfig
import com.example.model.SwitchFeedback
import com.example.model.TvPort
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class DiscoveredSystemInput(
  val inputId: String,
  val displayLabel: String,
  val portType: PortType,
  val connectionState: ConnectionState,
)

class TvHardwareController(private val context: Context) {

  private val httpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(3, TimeUnit.SECONDS)
      .readTimeout(3, TimeUnit.SECONDS)
      .writeTimeout(3, TimeUnit.SECONDS)
      .build()
  }

  private val tvInputManager: TvInputManager?
    get() =
      if (hasTvProvider()) {
        context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager
      } else {
        null
      }

  private fun hasTvProvider(): Boolean {
    val providerInfo =
      runCatching {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveContentProvider(
              TvContract.AUTHORITY,
              PackageManager.ComponentInfoFlags.of(0),
            )
          } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveContentProvider(TvContract.AUTHORITY, 0)
          }
        }
        .getOrNull()
    return providerInfo != null
  }

  fun inspectEnvironment(): HardwareEnvironmentStatus {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTv = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    val manufacturer = Build.MANUFACTURER.orEmpty()
    val model = Build.MODEL.orEmpty()
    val isAmazonFire =
      manufacturer.contains("Amazon", ignoreCase = true) ||
        model.startsWith("AFT", ignoreCase = true) ||
        context.packageManager.hasSystemFeature("amazon.hardware.fire_tv")

    val tifInputs = readDiscoveredInputs()
    val usbDevices = readConnectedUsbNames()
    val hasPicker = findSystemInputPickerIntent() != null

    return HardwareEnvironmentStatus(
      isTvDevice = isTv || isAmazonFire,
      isAmazonFireDevice = isAmazonFire,
      deviceModelLabel =
        listOf(manufacturer.trim(), model.trim())
          .filter { it.isNotBlank() }
          .joinToString(" ")
          .ifBlank { "Dispositivo Android" },
      discoveredTifInputsCount = tifInputs.size,
      connectedUsbDevices = usbDevices,
      hasSystemInputPicker = hasPicker,
    )
  }

  fun observeSystemInputs(): Flow<List<DiscoveredSystemInput>> = callbackFlow {
    trySend(readDiscoveredInputs())
    val manager = tvInputManager
    if (manager == null) {
      awaitClose {}
      return@callbackFlow
    }

    val callback =
      object : TvInputManager.TvInputCallback() {
        override fun onInputStateChanged(inputId: String, state: Int) {
          trySend(readDiscoveredInputs())
        }

        override fun onInputAdded(inputId: String) {
          trySend(readDiscoveredInputs())
        }

        override fun onInputRemoved(inputId: String) {
          trySend(readDiscoveredInputs())
        }

        override fun onInputUpdated(inputId: String) {
          trySend(readDiscoveredInputs())
        }
      }

    manager.registerCallback(callback, android.os.Handler(android.os.Looper.getMainLooper()))
    awaitClose { manager.unregisterCallback(callback) }
  }

  fun readConnectedUsbNames(): List<String> {
    val names = mutableListOf<String>()
    val storageManager = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && storageManager != null) {
      runCatching {
        storageManager.storageVolumes
          .filter { it.isRemovable }
          .forEach { volume ->
            val desc = volume.getDescription(context)
            if (!desc.isNullOrBlank()) names.add(desc)
          }
      }
    }

    val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
    runCatching {
      usbManager?.deviceList?.values?.forEach { device ->
        val label =
          device.productName?.takeIf { it.isNotBlank() }
            ?: device.manufacturerName?.takeIf { it.isNotBlank() }
            ?: "Dispositivo USB (${device.vendorId})"
        if (label !in names) names.add(label)
      }
    }
    return names
  }

  fun readDiscoveredInputs(): List<DiscoveredSystemInput> {
    val manager = tvInputManager ?: return emptyList()
    return runCatching {
        manager.tvInputList.map { info ->
          val label = info.loadLabel(context)?.toString()?.takeIf { it.isNotBlank() } ?: info.id
          val portType = mapTvInputType(info)
          val connState =
            when (manager.getInputState(info.id)) {
              TvInputManager.INPUT_STATE_CONNECTED -> ConnectionState.CONNECTED
              TvInputManager.INPUT_STATE_CONNECTED_STANDBY -> ConnectionState.STANDBY
              TvInputManager.INPUT_STATE_DISCONNECTED -> ConnectionState.DISCONNECTED
              else -> ConnectionState.AVAILABLE
            }
          DiscoveredSystemInput(
            inputId = info.id,
            displayLabel = label,
            portType = portType,
            connectionState = connState,
          )
        }
      }
      .getOrDefault(emptyList())
  }

  private fun mapTvInputType(info: TvInputInfo): PortType {
    return when (info.type) {
      TvInputInfo.TYPE_HDMI -> PortType.HDMI
      TvInputInfo.TYPE_TUNER -> PortType.TV_TUNER
      TvInputInfo.TYPE_COMPOSITE,
      TvInputInfo.TYPE_COMPONENT,
      TvInputInfo.TYPE_SVIDEO,
      TvInputInfo.TYPE_SCART -> PortType.AV
      TvInputInfo.TYPE_DISPLAY_PORT -> PortType.DISPLAY_PORT
      else -> {
        val label = info.loadLabel(context)?.toString().orEmpty()
        when {
          label.contains("USB", ignoreCase = true) -> PortType.USB
          label.contains("HDMI", ignoreCase = true) -> PortType.HDMI
          label.contains("TV", ignoreCase = true) -> PortType.TV_TUNER
          else -> PortType.CUSTOM
        }
      }
    }
  }

  suspend fun switchToPort(port: TvPort, config: SmartTvConfig): SwitchFeedback {
    // 1. Custom per-port webhook (Home Assistant, ESPHome IR/CEC bridge, etc.)
    if (port.customWebhookUrl.isNotBlank()) {
      val webhookResult = sendCustomWebhook(port.customWebhookUrl.trim())
      if (webhookResult.isSuccess) {
        return SwitchFeedback(
          portId = port.id,
          portLabel = port.label,
          methodUsed = "Webhook HTTP",
          message = "Comando enviado para ${port.label} via Webhook.",
          isSuccess = true,
        )
      }
    }

    // 2. Smart TV LAN IP control (works directly from Fire TV Stick over Wi-Fi)
    if (config.brand != SmartTvBrand.AUTO_SYSTEM_ONLY && config.tvIp.isNotBlank()) {
      val lanResult = sendSmartTvLanCommand(port, config)
      if (lanResult.isSuccess) {
        return SwitchFeedback(
          portId = port.id,
          portLabel = port.label,
          methodUsed = config.brand.label.substringBefore(" ("),
          message = "Porta ${port.label} acionada na TV (${config.tvIp}).",
          isSuccess = true,
        )
      } else {
        val errorReason = lanResult.exceptionOrNull()?.message ?: "Falha de conexão"
        return SwitchFeedback(
          portId = port.id,
          portLabel = port.label,
          methodUsed = "Rede Local Wi-Fi",
          message = "Não foi possível conectar em ${config.tvIp}: $errorReason",
          isSuccess = false,
        )
      }
    }

    // 3. Native Android TV / Fire TV Edition Input Framework (TIF passthrough)
    if (!port.systemInputId.isNullOrBlank()) {
      val launched = launchTifPassthrough(port.systemInputId)
      if (launched) {
        return SwitchFeedback(
          portId = port.id,
          portLabel = port.label,
          methodUsed = "TV Input Framework",
          message = "Alternando entrada do sistema para ${port.label}.",
          isSuccess = true,
        )
      }
    }

    // 4. Port-specific native Android intents (USB Storage / Live TV Channels)
    if (port.portType == PortType.USB) {
      val usbLaunched = launchUsbExplorer()
      if (usbLaunched) {
        return SwitchFeedback(
          portId = port.id,
          portLabel = port.label,
          methodUsed = "Armazenamento USB",
          message = "Abrindo explorador de mídia USB.",
          isSuccess = true,
        )
      }
    }

    if (port.portType == PortType.TV_TUNER) {
      val tvLaunched = launchLiveTvChannels()
      if (tvLaunched) {
        return SwitchFeedback(
          portId = port.id,
          portLabel = port.label,
          methodUsed = "Canais de TV",
          message = "Abrindo sintonizador de TV ao vivo.",
          isSuccess = true,
        )
      }
    }

    // 5. Fallback: Try launching the system TV Input Picker if supported on this Fire TV / Android TV
    if (openSystemInputPicker()) {
      return SwitchFeedback(
        portId = port.id,
        portLabel = port.label,
        methodUsed = "Seletor da TV",
        message = "Seletor de entradas do sistema aberto para escolher ${port.label}.",
        isSuccess = true,
      )
    }

    // 6. Informative Fire Stick guidance when external TV has no Wi-Fi IP configured
    return SwitchFeedback(
      portId = port.id,
      portLabel = port.label,
      methodUsed = "Perfil Selecionado",
      message =
        "${port.label} marcada. Para trocar portas de uma TV externa pelo Fire Stick, configure o IP da Smart TV em Configurar TV.",
      isSuccess = true,
    )
  }

  fun openSystemInputPicker(): Boolean {
    val intent = findSystemInputPickerIntent() ?: return false
    return runCatching {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
      }
      .getOrDefault(false)
  }

  private fun findSystemInputPickerIntent(): Intent? {
    val candidates = buildList {
      add(Intent("com.android.tv.action.VIEW_INPUTS"))
      add(Intent("android.media.tv.action.SETUP_INPUTS"))
      if (hasTvProvider()) {
        add(Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI))
      }
    }
    val pm = context.packageManager
    return candidates.firstOrNull { candidate ->
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.resolveActivity(candidate, PackageManager.ResolveInfoFlags.of(0)) != null
      } else {
        @Suppress("DEPRECATION") pm.resolveActivity(candidate, 0) != null
      }
    }
  }

  private fun launchTifPassthrough(inputId: String): Boolean {
    if (!hasTvProvider()) return false
    return runCatching {
        val uri = TvContract.buildChannelUriForPassthroughInput(inputId)
        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
      }
      .getOrDefault(false)
  }

  private fun launchLiveTvChannels(): Boolean {
    if (!hasTvProvider()) return false
    return runCatching {
        val intent =
          Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
      }
      .getOrDefault(false)
  }

  private fun launchUsbExplorer(): Boolean {
    val candidates =
      listOf(
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(
            DocumentsContract.buildRootsUri("com.android.externalstorage.documents"),
            "vnd.android.document/root",
          )
        },
        Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),
        Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
      )
    for (intent in candidates) {
      val launched =
        runCatching {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
          }
          .getOrDefault(false)
      if (launched) return true
    }
    return false
  }

  private suspend fun sendCustomWebhook(url: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val request =
          Request.Builder()
            .url(url)
            .post("{}".toRequestBody("application/json".toMediaType()))
            .build()
        httpClient.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            error("HTTP ${response.code}")
          }
        }
      }
    }

  private suspend fun sendSmartTvLanCommand(port: TvPort, config: SmartTvConfig): Result<Unit> =
    withContext(Dispatchers.IO) {
      val ip = config.tvIp.trim()
      when (config.brand) {
        SmartTvBrand.ROKU_TCL_PHILCO -> sendRokuEcpCommand(ip, port)
        SmartTvBrand.SONY_BRAVIA -> sendSonyBraviaCommand(ip, config.preSharedKey, port)
        SmartTvBrand.PHILIPS_JOINTSPACE -> sendPhilipsJointSpaceCommand(ip, port)
        SmartTvBrand.CUSTOM_WEBHOOK,
        SmartTvBrand.AUTO_SYSTEM_ONLY -> Result.failure(IllegalStateException("Sem URL configurada"))
      }
    }

  private fun sendRokuEcpCommand(ip: String, port: TvPort): Result<Unit> = runCatching {
    val ecpKey = buildRokuEcpKey(port)
    val base = normalizeHttpBase(ip, 8060)
    val url =
      if (port.portType == PortType.USB) {
        "$base/launch/2213" // Roku Media Player for USB
      } else {
        "$base/keypress/$ecpKey"
      }
    val request = Request.Builder().url(url).post("".toRequestBody(null)).build()
    httpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) error("ECP HTTP ${response.code}")
    }
  }

  private fun sendSonyBraviaCommand(ip: String, psk: String, port: TvPort): Result<Unit> =
    runCatching {
      val base = normalizeHttpBase(ip, 80)
      val uri = buildSonyInputUri(port)
      val payload =
        JSONObject().apply {
          put("method", "setPlayContent")
          put("id", 1)
          put("version", "1.0")
          put("params", JSONArray().put(JSONObject().put("uri", uri)))
        }
      val builder =
        Request.Builder()
          .url("$base/sony/avContent")
          .post(payload.toString().toRequestBody("application/json".toMediaType()))
      if (psk.isNotBlank()) {
        builder.header("X-Auth-PSK", psk.trim())
      }
      httpClient.newCall(builder.build()).execute().use { response ->
        if (!response.isSuccessful) error("Bravia HTTP ${response.code}")
      }
    }

  private fun sendPhilipsJointSpaceCommand(ip: String, port: TvPort): Result<Unit> = runCatching {
    val base = normalizeHttpBase(ip, 1925)
    val endpoint =
      if (port.portType == PortType.TV_TUNER) "$base/6/activities/tv" else "$base/6/input/key"
    val bodyJson =
      if (port.portType == PortType.TV_TUNER) {
        JSONObject().toString()
      } else {
        JSONObject().put("key", "Source").toString()
      }
    val request =
      Request.Builder()
        .url(endpoint)
        .post(bodyJson.toRequestBody("application/json".toMediaType()))
        .build()
    httpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) error("Philips HTTP ${response.code}")
    }
  }

  companion object {
    fun normalizeHttpBase(ipOrHost: String, defaultPort: Int): String {
      val cleaned = ipOrHost.trim().removeSuffix("/")
      if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
        return cleaned
      }
      return if (cleaned.contains(":")) {
        "http://$cleaned"
      } else {
        "http://$cleaned:$defaultPort"
      }
    }

    fun buildRokuEcpKey(port: TvPort): String {
      return when (port.portType) {
        PortType.HDMI -> "InputHDMI${port.portNumber.coerceIn(1, 4)}"
        PortType.TV_TUNER -> "InputTuner"
        PortType.AV -> "InputAV1"
        PortType.USB -> "InputAV1"
        PortType.DISPLAY_PORT,
        PortType.CUSTOM -> "InputHDMI${port.portNumber.coerceIn(1, 4)}"
      }
    }

    fun buildSonyInputUri(port: TvPort): String {
      return when (port.portType) {
        PortType.HDMI -> "extInput:hdmi?port=${port.portNumber.coerceAtLeast(1)}"
        PortType.AV -> "extInput:composite?port=${port.portNumber.coerceAtLeast(1)}"
        PortType.TV_TUNER -> "tv:dvbt"
        PortType.USB -> "extInput:hdmi?port=1"
        PortType.DISPLAY_PORT,
        PortType.CUSTOM -> "extInput:hdmi?port=${port.portNumber.coerceAtLeast(1)}"
      }
    }
  }
}
