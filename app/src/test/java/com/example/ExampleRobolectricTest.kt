package com.example

import android.app.Application
import android.content.Context
import android.view.KeyEvent
import androidx.test.core.app.ApplicationProvider
import com.example.model.MenuButtonBehavior
import com.example.model.SmartTvConfig
import com.example.ui.TvPortsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Portas TV", appName)
  }

  @Test
  fun `pressing three lines menu key toggles quick port selector`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = TvPortsViewModel(app)

    assertFalse(viewModel.uiState.value.isQuickMenuOpen)

    val consumed = viewModel.onHardwareKeyDown(KeyEvent.KEYCODE_MENU)
    assertTrue(consumed)
    assertTrue(viewModel.uiState.value.isQuickMenuOpen)

    viewModel.onHardwareKeyDown(KeyEvent.KEYCODE_MENU)
    assertFalse(viewModel.uiState.value.isQuickMenuOpen)
  }

  @Test
  fun `three lines menu in cycle mode advances to next port`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = TvPortsViewModel(app)

    viewModel.saveSmartTvConfig(
      SmartTvConfig(menuBehavior = MenuButtonBehavior.CYCLE_NEXT_PORT)
    )
    repeat(20) {
      ShadowLooper.idleMainLooper()
      if (viewModel.uiState.value.smartTvConfig.menuBehavior == MenuButtonBehavior.CYCLE_NEXT_PORT) {
        return@repeat
      }
      delay(50)
    }
    assertEquals(
      MenuButtonBehavior.CYCLE_NEXT_PORT,
      viewModel.uiState.value.smartTvConfig.menuBehavior,
    )

    viewModel.onHardwareKeyDown(KeyEvent.KEYCODE_MENU)
    ShadowLooper.idleMainLooper()
    assertEquals("hdmi_2", viewModel.uiState.value.activePortId)
  }
}
