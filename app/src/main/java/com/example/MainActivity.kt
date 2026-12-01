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
          onHardwareKeyDown = { keyCode -> viewModel.onHardwareKeyDown(keyCode) },
          onSelectPort = { viewModel.selectPort(it) },
          onRemoteCommand = { viewModel.executeRemoteCommand(it) },
          onToggleQuickMenu = { viewModel.onThreeLinesMenuPressed() },
          onDismissQuickMenu = { viewModel.setQuickMenuOpen(false) },
          onOpenSystemPicker = { viewModel.openSystemInputPicker() },
          onOpenRemoteControl = { viewModel.openRemoteControl() },
          onCloseRemoteControl = { viewModel.closeRemoteControl() },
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

  override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
    if (event.repeatCount == 0 && viewModel.onHardwareKeyDown(keyCode)) {
      return true
    }
    return super.onKeyDown(keyCode, event)
  }
}
