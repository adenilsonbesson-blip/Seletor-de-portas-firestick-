package com.example

import com.example.hardware.TvHardwareController
import com.example.model.DefaultTvPorts
import com.example.model.PortType
import com.example.model.RemoteCommand
import com.example.model.TvPort
import com.example.model.TvPortsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `default ports include hdmi1 hdmi2 usb and tv`() {
    val ports = DefaultTvPorts.initial()
    val ids = ports.map { it.id }
    assertTrue(ids.contains("hdmi_1"))
    assertTrue(ids.contains("hdmi_2"))
    assertTrue(ids.contains("usb_1"))
    assertTrue(ids.contains("tv_tuner"))
  }

  @Test
  fun `smart tv port command builders map hdmi2 and tv correctly`() {
    val hdmi2 =
      TvPort(
        id = "hdmi_2",
        label = "HDMI 2",
        subtitle = "",
        portType = PortType.HDMI,
        portNumber = 2,
      )
    val tv = TvPort(id = "tv_tuner", label = "TV", subtitle = "", portType = PortType.TV_TUNER)

    assertEquals("InputHDMI2", TvHardwareController.buildRokuEcpKey(hdmi2))
    assertEquals("InputTuner", TvHardwareController.buildRokuEcpKey(tv))
    assertEquals("extInput:hdmi?port=2", TvHardwareController.buildSonyInputUri(hdmi2))
    assertEquals(
      "http://192.168.1.50:8060",
      TvHardwareController.normalizeHttpBase("192.168.1.50", 8060),
    )
  }

  @Test
  fun `remote key builders map all fire stick buttons accurately`() {
    assertEquals("VolumeUp", TvHardwareController.buildRokuRemoteKey(RemoteCommand.VOLUME_UP))
    assertEquals("VolumeDown", TvHardwareController.buildRokuRemoteKey(RemoteCommand.VOLUME_DOWN))
    assertEquals("VolumeMute", TvHardwareController.buildRokuRemoteKey(RemoteCommand.VOLUME_MUTE))
    assertEquals("Play", TvHardwareController.buildRokuRemoteKey(RemoteCommand.MEDIA_PLAY_PAUSE))
    assertEquals("Rev", TvHardwareController.buildRokuRemoteKey(RemoteCommand.MEDIA_REWIND))
    assertEquals("Fwd", TvHardwareController.buildRokuRemoteKey(RemoteCommand.MEDIA_FAST_FORWARD))
    assertEquals("Power", TvHardwareController.buildRokuRemoteKey(RemoteCommand.TV_POWER))
    assertEquals("Home", TvHardwareController.buildRokuRemoteKey(RemoteCommand.TV_HOME))
    assertEquals("Back", TvHardwareController.buildRokuRemoteKey(RemoteCommand.TV_BACK))
    assertEquals("ChannelUp", TvHardwareController.buildRokuRemoteKey(RemoteCommand.CHANNEL_UP))
    assertEquals("ChannelDown", TvHardwareController.buildRokuRemoteKey(RemoteCommand.CHANNEL_DOWN))

    assertEquals("PlayPause", TvHardwareController.buildPhilipsRemoteKey(RemoteCommand.MEDIA_PLAY_PAUSE))
    assertEquals("Standby", TvHardwareController.buildPhilipsRemoteKey(RemoteCommand.TV_POWER))
    assertEquals("/sony/audio", TvHardwareController.buildSonyRemotePayload(RemoteCommand.VOLUME_UP).first)
    assertEquals("/sony/system", TvHardwareController.buildSonyRemotePayload(RemoteCommand.TV_POWER).first)
  }

  @Test
  fun `ui state filters disabled ports`() {
    val ports =
      DefaultTvPorts.initial().map {
        if (it.id == "av_1") it.copy(isEnabled = false) else it
      }
    val state = TvPortsUiState(ports = ports, activePortId = "hdmi_2")
    assertEquals("HDMI 2", state.activePort?.label)
    assertTrue(state.enabledPorts.none { it.id == "av_1" })
  }
}
