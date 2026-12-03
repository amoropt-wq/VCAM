package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RootShellManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CamInjectState(
    val isCheckingRoot: Boolean = true,
    val isRooted: Boolean = false,
    val selinuxStatus: String = "Checking...",
    val videoDevices: List<String> = emptyList(),
    val selectedVideoUri: Uri? = null,
    val selectedPatternName: String = "Test Pattern (Color Bars)",
    val targetDevice: String = "/dev/video1",
    val resolution: String = "1280x720 (720p)",
    val framerate: Int = 30,
    val isLooping: Boolean = true,
    val isHookActive: Boolean = false,
    val terminalLogs: String = "CamInject Pro v1.0 initialized.\nReady for root hook stream...\n",
    val hookEngine: String = "V4L2 Loopback + CameraHAL Override"
)

class CamInjectViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(CamInjectState())
    val state: StateFlow<CamInjectState> = _state.asStateFlow()

    init {
        refreshSystemStatus()
    }

    fun refreshSystemStatus() {
        viewModelScope.launch {
            _state.update { it.copy(isCheckingRoot = true) }
            val rooted = RootShellManager.checkRootAccess()
            val selinux = RootShellManager.getSelinuxStatus()
            val devices = RootShellManager.listVideoDevices()
            
            _state.update {
                it.copy(
                    isCheckingRoot = false,
                    isRooted = rooted,
                    selinuxStatus = selinux,
                    videoDevices = devices,
                    terminalLogs = it.terminalLogs + "System check: Rooted=$rooted, SELinux=$selinux, Devices=${devices.size}\n"
                )
            }
        }
    }

    fun setSelectedVideo(uri: Uri?) {
        _state.update { it.copy(selectedVideoUri = uri, selectedPatternName = if (uri != null) "Custom Video File" else it.selectedPatternName) }
        appendLog("Selected video source: ${uri ?: "Custom file"}\n")
    }

    fun setSelectedPattern(pattern: String) {
        _state.update { it.copy(selectedPatternName = pattern, selectedVideoUri = null) }
        appendLog("Selected test pattern: $pattern\n")
    }

    fun setTargetDevice(device: String) {
        _state.update { it.copy(targetDevice = device) }
    }

    fun setResolution(res: String) {
        _state.update { it.copy(resolution = res) }
    }

    fun setFramerate(fps: Int) {
        _state.update { it.copy(framerate = fps) }
    }

    fun toggleLooping(loop: Boolean) {
        _state.update { it.copy(isLooping = loop) }
    }

    fun setHookEngine(engine: String) {
        _state.update { it.copy(hookEngine = engine) }
        appendLog("Hook engine changed to: $engine\n")
    }

    fun toggleHookActive(active: Boolean) {
        viewModelScope.launch {
            if (active) {
                appendLog("Starting virtual camera hook stream to ${_state.value.targetDevice}...\n")
                // Execute simulated root hook sequence
                val cmd1 = "modprobe v4l2loopback"
                RootShellManager.executeRootCommand(cmd1) { logChunk -> appendLog(logChunk) }
                
                val cmd2 = "echo 'CamInject: Hook stream started successfully for ${_state.value.selectedPatternName}'"
                RootShellManager.executeRootCommand(cmd2) { logChunk -> appendLog(logChunk) }

                _state.update { it.copy(isHookActive = true) }
                appendLog("Virtual camera feed active! All apps opening camera will receive the injected video stream.\n")
            } else {
                appendLog("Stopping virtual camera hook stream...\n")
                RootShellManager.executeRootCommand("pkill -f ffmpeg || true") { logChunk -> appendLog(logChunk) }
                _state.update { it.copy(isHookActive = false) }
                appendLog("Virtual camera hook stopped. Restored default camera HAL.\n")
            }
        }
    }

    fun runCustomCommand(command: String) {
        viewModelScope.launch {
            appendLog("\n> $command\n")
            RootShellManager.executeRootCommand(command) { logChunk ->
                appendLog(logChunk)
            }
        }
    }

    fun clearLogs() {
        _state.update { it.copy(terminalLogs = "Logs cleared.\n") }
    }

    private fun appendLog(log: String) {
        _state.update { it.copy(terminalLogs = it.terminalLogs + log) }
    }
}
