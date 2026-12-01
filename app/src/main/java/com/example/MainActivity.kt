package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.TvPortsScreen
import com.example.ui.TvPortsViewModel
import com.example.ui.theme.PortasTvTheme

class MainActivity : ComponentActivity() {

  private val viewModel: TvPortsViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PortasTvTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        TvPortsScreen(
          uiState = uiState,
          onSelectPort = { viewModel.selectPort(it) },
          onToggleQuickMenu = { viewModel.onThreeLinesMenuPressed() },
          onDismissQuickMenu = { viewModel.setQuickMenuOpen(false) },
          onOpenSystemPicker = { viewModel.openSystemInputPicker() },
          onOpenSettings = { viewModel.openSettings() },
          onCloseSettings = { viewModel.closeSettings() },
          onSaveSettings = { viewModel.saveSmartTvConfig(it) },
          onResetDefaultPorts = { viewModel.resetDefaultPorts() },
          onEditPort = { viewModel.startEditPort(it) },
          onSaveEditedPort = { viewModel.saveEditedPort(it) },
          onCancelEditPort = { viewModel.cancelEditPort() },
          onStartAddCustomPort = { viewModel.startAddCustomPort() },
          onAddCustomPort = { label, subtitle, type, number, webhook ->
            viewModel.addCustomPort(label, subtitle, type, number, webhook)
          },
          onCancelAddCustomPort = { viewModel.cancelAddCustomPort() },
          onRefreshHardware = { viewModel.refreshHardware() },
          onDismissFeedback = { viewModel.dismissFeedback() },
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshHardware()
  }

  override fun dispatchKeyEvent(event: KeyEvent): Boolean {
    if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
      if (viewModel.onHardwareKeyDown(event.keyCode)) {
        return true
      }
    }
    return super.dispatchKeyEvent(event)
  }
}
