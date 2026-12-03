package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.viewmodel.CamInjectState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HookControlScreen(
    state: CamInjectState,
    onTargetDeviceChanged: (String) -> Unit,
    onResolutionChanged: (String) -> Unit,
    onFramerateChanged: (Int) -> Unit,
    onLoopingChanged: (Boolean) -> Unit,
    onEngineChanged: (String) -> Unit,
    onToggleHook: (Boolean) -> Unit
) {
    val scrollState = rememberScrollState()

    val devices = listOf("/dev/video0", "/dev/video1", "/dev/video2", "CameraHAL Hook Mode")
    val resolutions = listOf("640x480 (VGA)", "1280x720 (720p)", "1920x1080 (1080p)")
    val framerates = listOf(15, 30, 60)
    val engines = listOf("V4L2 Loopback + CameraHAL", "Xposed / LSPosed Hook", "Binder Proxy Interceptor")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Virtual Camera Hook Control",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Configure parameters for video-to-camera routing, device node injection, and root execution privileges.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Master Start / Stop Button Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (state.isHookActive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (state.isHookActive) Icons.Default.CastConnected else Icons.Default.Cast,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (state.isHookActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (state.isHookActive) "Hook Stream is ACTIVE" else "Hook Stream is Stopped",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (state.isHookActive) "Streaming ${state.selectedPatternName} to ${state.targetDevice}" else "Tap start to inject video stream into system camera apps",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = { onToggleHook(!state.isHookActive) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isHookActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (state.isHookActive) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.isHookActive) "STOP VIRTUAL CAMERA HOOK" else "START ROOT VIDEO HOOK",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Configuration Parameters
        Text(
            text = "Injection Settings",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Target Device Node Dropdown / Selection
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Target Camera Node", fontWeight = FontWeight.Bold)
                devices.forEach { device ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = device, style = MaterialTheme.typography.bodyMedium)
                        RadioButton(
                            selected = state.targetDevice == device,
                            onClick = { onTargetDeviceChanged(device) }
                        )
                    }
                }
            }
        }

        // Resolution & FPS Settings
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Video Resolution", fontWeight = FontWeight.Bold)
                resolutions.forEach { res ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = res, style = MaterialTheme.typography.bodyMedium)
                        RadioButton(
                            selected = state.resolution == res,
                            onClick = { onResolutionChanged(res) }
                        )
                    }
                }

                Divider()

                Text(text = "Target Framerate (FPS)", fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    framerates.forEach { fps ->
                        FilterChip(
                            selected = state.framerate == fps,
                            onClick = { onFramerateChanged(fps) },
                            label = { Text("$fps FPS") }
                        )
                    }
                }
            }
        }

        // Hook Engine Mode
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Hook Engine & Driver Mode", fontWeight = FontWeight.Bold)
                engines.forEach { engine ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = engine, style = MaterialTheme.typography.bodyMedium)
                        RadioButton(
                            selected = state.hookEngine == engine,
                            onClick = { onEngineChanged(engine) }
                        )
                    }
                }
            }
        }
    }
}
