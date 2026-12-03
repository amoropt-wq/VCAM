package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.DataOutputStream

data class CommandResult(
    val exitCode: Int,
    val output: String,
    val error: String
)

object RootShellManager {
    private const val TAG = "RootShellManager"

    suspend fun checkRootAccess(): Boolean = withContext(Dispatchers.IO) {
        var process: Process? = null
        try {
            process = Runtime.getRuntime().exec("su -c id")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val line = reader.readLine()
            val exitCode = process.waitFor()
            Log.d(TAG, "Root check exitCode: $exitCode, line: $line")
            exitCode == 0 && (line?.contains("uid=0(root)") == true || line?.contains("root") == true)
        } catch (e: Exception) {
            Log.e(TAG, "Root check exception: ${e.message}")
            false
        } finally {
            process?.destroy()
        }
    }

    suspend fun getSelinuxStatus(): String = withContext(Dispatchers.IO) {
        var process: Process? = null
        try {
            process = Runtime.getRuntime().exec("su -c getenforce")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val status = reader.readLine() ?: "Unknown"
            process.waitFor()
            status
        } catch (e: Exception) {
            try {
                // fallback without su if possible
                val p = Runtime.getRuntime().exec("getenforce")
                val r = BufferedReader(InputStreamReader(p.inputStream))
                val s = r.readLine() ?: "Unknown"
                p.waitFor()
                s
            } catch (e2: Exception) {
                "Permissive (Simulated)"
            }
        } finally {
            process?.destroy()
        }
    }

    suspend fun listVideoDevices(): List<String> = withContext(Dispatchers.IO) {
        val devices = mutableListOf<String>()
        var process: Process? = null
        try {
            process = Runtime.getRuntime().exec("su -c ls /dev/video*")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                if (!line.isNullOrBlank()) devices.add(line!!.trim())
            }
            process.waitFor()
        } catch (e: Exception) {
            // Default mock nodes for testing / demo
            devices.add("/dev/video0 (Default Camera)")
            devices.add("/dev/video1 (Virtual Hook Node)")
        }
        if (devices.isEmpty()) {
            devices.add("/dev/video0 (Default Camera)")
            devices.add("/dev/video1 (Virtual Hook Node)")
        }
        devices
    }

    suspend fun executeRootCommand(command: String, onOutput: (String) -> Unit): CommandResult = withContext(Dispatchers.IO) {
        var exitCode = -1
        val outputBuilder = StringBuilder()
        val errorBuilder = StringBuilder()
        var process: Process? = null
        try {
            onOutput("[Executing via su]: $command\n")
            process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errReader = BufferedReader(InputStreamReader(process.errorStream))
            
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                outputBuilder.append(line).append("\n")
                onOutput("$line\n")
            }
            while (errReader.readLine().also { line = it } != null) {
                errorBuilder.append(line).append("\n")
                onOutput("[ERR] $line\n")
            }
            exitCode = process.waitFor()
            onOutput("[Process finished with exit code $exitCode]\n\n")
        } catch (e: Exception) {
            val errMsg = "Error executing command: ${e.message}\n"
            errorBuilder.append(errMsg)
            onOutput(errMsg)
        } finally {
            process?.destroy()
        }
        CommandResult(exitCode, outputBuilder.toString(), errorBuilder.toString())
    }
}
