package com.android3105.core

import android.util.Log
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter

class RootShell {

    private var suProcess: Process? = null
    private var suWriter: BufferedWriter? = null
    private var suReader: BufferedReader? = null
    private var _isAvailable = false
    private var _isMagiskInstalled = false

    init {
        checkAvailability()
    }

    private fun checkAvailability() {
        try {
            val process = Runtime.getRuntime().exec("su -c exit")
            val exitCode = process.waitFor()
            _isAvailable = exitCode == 0

            if (_isAvailable) {
                checkMagisk()
            }
        } catch (e: Exception) {
            _isAvailable = false
            Log.e("RootShell", "Root check failed", e)
        }
    }

    private fun checkMagisk() {
        try {
            val result = executeCommand("which magisk")
            _isMagiskInstalled = result.trim().isNotEmpty()
        } catch (e: Exception) {
            _isMagiskInstalled = false
        }
    }

    fun isAvailable(): Boolean = _isAvailable

    fun isMagiskInstalled(): Boolean = _isMagiskInstalled

    private fun ensureSuShell() {
        if (suProcess == null || suProcess!!.exitValue() != 0) {
            try {
                suProcess = Runtime.getRuntime().exec("su")
                suWriter = BufferedWriter(OutputStreamWriter(suProcess!!.outputStream))
                suReader = BufferedReader(InputStreamReader(suProcess!!.inputStream))
            } catch (e: Exception) {
                Log.e("RootShell", "Failed to start su shell", e)
                throw RootException("Failed to start root shell")
            }
        }
    }

    @Throws(RootException::class)
    fun executeCommand(command: String): String {
        ensureSuShell()
        return try {
            suWriter!!.write("$command\n")
            suWriter!!.flush()

            val output = StringBuilder()
            var line: String?
            val startTime = System.currentTimeMillis()

            while (true) {
                line = suReader!!.readLine()
                if (line == null) break
                if (line.endsWith("# ") || line.endsWith("$ ")) break
                output.append(line).append("\n")

                if (System.currentTimeMillis() - startTime > 30000) {
                    throw RootException("Command timeout")
                }
            }
            output.toString().trim()
        } catch (e: Exception) {
            Log.e("RootShell", "Command failed: $command", e)
            throw RootException("Command failed: ${e.message}")
        }
    }

    @Throws(RootException::class)
    fun executeCommands(commands: List<String>): List<String> {
        ensureSuShell()
        return try {
            commands.map { cmd ->
                suWriter!!.write("$cmd\n")
                suWriter!!.flush()

                val output = StringBuilder()
                var line: String?
                val startTime = System.currentTimeMillis()

                while (true) {
                    line = suReader!!.readLine()
                    if (line == null) break
                    if (line.endsWith("# ") || line.endsWith("$ ")) break
                    output.append(line).append("\n")

                    if (System.currentTimeMillis() - startTime > 30000) {
                        throw RootException("Command timeout")
                    }
                }
                output.toString().trim()
            }
        } catch (e: Exception) {
            Log.e("RootShell", "Commands failed", e)
            throw RootException("Commands failed: ${e.message}")
        }
    }

    @Throws(RootException::class)
    fun executeCommandWithExitCode(command: String): Pair<Int, String> {
        ensureSuShell()
        return try {
            suWriter!!.write("$command\n")
            suWriter!!.write("echo \$?\n")
            suWriter!!.flush()

            val output = StringBuilder()
            var line: String?
            var exitCode = -1
            val startTime = System.currentTimeMillis()

            while (true) {
                line = suReader!!.readLine()
                if (line == null) break
                if (line.matches("\\d+".toRegex())) {
                    exitCode = line.toIntOrNull() ?: -1
                    break
                }
                output.append(line).append("\n")

                if (System.currentTimeMillis() - startTime > 30000) {
                    throw RootException("Command timeout")
                }
            }
            Pair(exitCode, output.toString().trim())
        } catch (e: Exception) {
            Log.e("RootShell", "Command failed: $command", e)
            throw RootException("Command failed: ${e.message}")
        }
    }

    fun close() {
        try {
            suWriter?.write("exit\n")
            suWriter?.flush()
            suProcess?.waitFor()
        } catch (e: Exception) {
            Log.e("RootShell", "Error closing shell", e)
        } finally {
            try {
                suReader?.close()
                suWriter?.close()
                suProcess?.destroy()
            } catch (e: Exception) {
                // Ignore
            }
            suProcess = null
            suWriter = null
            suReader = null
        }
    }

    class RootException(message: String) : Exception(message)
}
