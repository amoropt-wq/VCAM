package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.CamInjectViewModel

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permissions
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                )
            )
        }

        setContent {
            MyApplicationTheme {
                val viewModel: CamInjectViewModel = viewModel()
                val state by viewModel.state.collectAsState()
                var selectedTab by remember { mutableIntStateOf(0) }

                val items = listOf("Home", "Source", "Hook", "Terminal", "Settings")
                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.VideoLibrary,
                    Icons.Default.Tune,
                    Icons.Default.Terminal,
                    Icons.Default.Settings
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            items.forEachIndexed { index, item ->
                                NavigationBarItem(
                                    icon = { Icon(icons[index], contentDescription = item) },
                                    label = { Text(item) },
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    when (selectedTab) {
                        0 -> HomeScreen(
                            state = state,
                            onRefresh = { viewModel.refreshSystemStatus() },
                            onNavigateToHook = { selectedTab = 2 },
                            onNavigateToSource = { selectedTab = 1 }
                        )
                        1 -> VideoSourceScreen(
                            state = state,
                            onVideoSelected = { viewModel.setSelectedVideo(it) },
                            onPatternSelected = { viewModel.setSelectedPattern(it) }
                        )
                        2 -> HookControlScreen(
                            state = state,
                            onTargetDeviceChanged = { viewModel.setTargetDevice(it) },
                            onResolutionChanged = { viewModel.setResolution(it) },
                            onFramerateChanged = { viewModel.setFramerate(it) },
                            onLoopingChanged = { viewModel.toggleLooping(it) },
                            onEngineChanged = { viewModel.setHookEngine(it) },
                            onToggleHook = { viewModel.toggleHookActive(it) }
                        )
                        3 -> TerminalScreen(
                            state = state,
                            onRunCommand = { viewModel.runCustomCommand(it) },
                            onClearLogs = { viewModel.clearLogs() }
                        )
                        4 -> SettingsScreen()
                    }
                }
            }
        }
    }
}
