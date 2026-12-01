package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.model.DefaultTvPorts
import com.example.model.MenuButtonBehavior
import com.example.model.PortType
import com.example.model.SmartTvBrand
import com.example.model.SmartTvConfig
import com.example.model.TvPort
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class TvPreferencesRepository(private val context: Context) {

  private val dataStore: DataStore<Preferences> by lazy {
    val file = context.applicationContext.preferencesDataStoreFile("portas_tv_prefs")
    instances.getOrPut(file.absolutePath) {
      PreferenceDataStoreFactory.create(
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
        produceFile = { file },
      )
    }
  }

  private companion object {
    val instances = ConcurrentHashMap<String, DataStore<Preferences>>()
  }

  private object Keys {
    val ACTIVE_PORT_ID = stringPreferencesKey("active_port_id")
    val SMART_TV_BRAND = stringPreferencesKey("smart_tv_brand")
    val SMART_TV_IP = stringPreferencesKey("smart_tv_ip")
    val SMART_TV_PSK = stringPreferencesKey("smart_tv_psk")
    val MENU_BEHAVIOR = stringPreferencesKey("menu_behavior")
    val PORTS_JSON = stringPreferencesKey("ports_json")
  }

  val activePortIdFlow: Flow<String> =
    dataStore.data.map { prefs -> prefs[Keys.ACTIVE_PORT_ID] ?: "hdmi_1" }

  val smartTvConfigFlow: Flow<SmartTvConfig> =
    dataStore.data.map { prefs ->
      val brand =
        prefs[Keys.SMART_TV_BRAND]?.let { name ->
          SmartTvBrand.entries.firstOrNull { it.name == name }
        } ?: SmartTvBrand.AUTO_SYSTEM_ONLY
      val menuBehavior =
        prefs[Keys.MENU_BEHAVIOR]?.let { name ->
          MenuButtonBehavior.entries.firstOrNull { it.name == name }
        } ?: MenuButtonBehavior.OPEN_SELECTOR
      SmartTvConfig(
        brand = brand,
        tvIp = prefs[Keys.SMART_TV_IP].orEmpty(),
        preSharedKey = prefs[Keys.SMART_TV_PSK].orEmpty(),
        menuBehavior = menuBehavior,
      )
    }

  val customPortsFlow: Flow<List<TvPort>> =
    dataStore.data.map { prefs ->
      val raw = prefs[Keys.PORTS_JSON]
      if (raw.isNullOrBlank()) {
        DefaultTvPorts.initial()
      } else {
        decodePorts(raw).ifEmpty { DefaultTvPorts.initial() }
      }
    }

  suspend fun saveActivePortId(portId: String) {
    dataStore.edit { prefs -> prefs[Keys.ACTIVE_PORT_ID] = portId }
  }

  suspend fun saveSmartTvConfig(config: SmartTvConfig) {
    dataStore.edit { prefs ->
      prefs[Keys.SMART_TV_BRAND] = config.brand.name
      prefs[Keys.SMART_TV_IP] = config.tvIp.trim()
      prefs[Keys.SMART_TV_PSK] = config.preSharedKey.trim()
      prefs[Keys.MENU_BEHAVIOR] = config.menuBehavior.name
    }
  }

  suspend fun savePorts(ports: List<TvPort>) {
    dataStore.edit { prefs -> prefs[Keys.PORTS_JSON] = encodePorts(ports) }
  }

  private fun encodePorts(ports: List<TvPort>): String {
    val array = JSONArray()
    ports.forEach { port ->
      val obj =
        JSONObject().apply {
          put("id", port.id)
          put("label", port.label)
          put("subtitle", port.subtitle)
          put("portType", port.portType.name)
          put("portNumber", port.portNumber)
          put("customWebhookUrl", port.customWebhookUrl)
          put("isEnabled", port.isEnabled)
        }
      array.put(obj)
    }
    return array.toString()
  }

  private fun decodePorts(raw: String): List<TvPort> {
    return runCatching {
        val array = JSONArray(raw)
        buildList {
          for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val typeName = obj.optString("portType", PortType.HDMI.name)
            val portType =
              PortType.entries.firstOrNull { it.name == typeName } ?: PortType.CUSTOM
            add(
              TvPort(
                id = obj.getString("id"),
                label = obj.getString("label"),
                subtitle = obj.optString("subtitle", ""),
                portType = portType,
                portNumber = obj.optInt("portNumber", 1),
                customWebhookUrl = obj.optString("customWebhookUrl", ""),
                isEnabled = obj.optBoolean("isEnabled", true),
              )
            )
          }
        }
      }
      .getOrDefault(emptyList())
  }
}
