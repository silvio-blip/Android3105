package com.android3105.features.magisk

import com.android3105.core.AppResult
import com.android3105.core.RootShell
import com.android3105.data.model.MagiskModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.zip.ZipFile

class MagiskRepository(private val rootShell: RootShell) {

    private val MAGISK_PATH = "/data/adb/modules"
    private val MAGISK_BIN = "/data/adb/magisk"

    suspend fun isMagiskInstalled(): AppResult<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val result = rootShell.executeCommandWithExitCode("test -f '$MAGISK_BIN' && echo yes")
                AppResult.success(result.first == 0)
            } catch (e: Exception) {
                AppResult.success(false)
            }
        }
    }

    suspend fun getMagiskVersion(): AppResult<String> {
        return withContext(Dispatchers.IO) {
            try {
                val output = rootShell.executeCommand("$MAGISK_BIN --version")
                AppResult.success(output.trim())
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun listInstalledModules(): AppResult<List<MagiskModule>> {
        return withContext(Dispatchers.IO) {
            try {
                if (!rootShell.isAvailable()) {
                    return@withContext AppResult.failure(Exception("Root access required"))
                }

                val command = "ls -1 '$MAGISK_PATH' 2>/dev/null"
                val output = rootShell.executeCommand(command)

                val modules = mutableListOf<MagiskModule>()
                val moduleDirs = output.lines().filter { it.isNotEmpty() }

                for (dir in moduleDirs) {
                    val modulePath = "$MAGISK_PATH/$dir"
                    val module = parseModule(modulePath, dir)
                    if (module != null) {
                        modules.add(module)
                    }
                }

                AppResult.success(modules.sortedBy { it.name })
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    private fun parseModule(modulePath: String, id: String): MagiskModule? {
        try {
            val modulePropPath = "$modulePath/module.prop"
            val escapedPath = modulePropPath.replace("'", "'\\''")
            val output = rootShell.executeCommand("cat '$escapedPath' 2>/dev/null")

            var name = id
            var version = "1.0"
            var versionCode = 1
            var author: String? = null
            var description: String? = null
            var license: String? = null
            var minMagisk = 20000
            var supportUrl: String? = null

            for (line in output.lines()) {
                val parts = line.split("=", limit = 2)
                if (parts.size == 2) {
                    when (parts[0].trim()) {
                        "id" -> {} // Already have it
                        "name" -> name = parts[1].trim()
                        "version" -> version = parts[1].trim()
                        "versionCode" -> versionCode = parts[1].trim().toIntOrNull() ?: 1
                        "author" -> author = parts[1].trim()
                        "description" -> description = parts[1].trim()
                        "license" -> license = parts[1].trim()
                        "minMagisk" -> minMagisk = parts[1].trim().toIntOrNull() ?: 20000
                        "support" -> supportUrl = parts[1].trim()
                    }
                }
            }

            val disableFile = "$modulePath/disable"
            val disableCheck = rootShell.executeCommandWithExitCode("test -f '$disableFile' && echo disabled")
            val isEnabled = disableCheck.first != 0

            val updateFile = "$modulePath/update"
            val updateCheck = rootShell.executeCommandWithExitCode("test -f '$updateFile' && echo update")
            val updateAvailable = updateCheck.first == 0

            return MagiskModule(
                id = id,
                name = name,
                version = version,
                versionCode = versionCode,
                author = author,
                description = description,
                license = license,
                minMagisk = minMagisk,
                supportUrl = supportUrl,
                isInstalled = true,
                isEnabled = isEnabled,
                installPath = modulePath,
                installDate = System.currentTimeMillis(),
                updateAvailable = updateAvailable
            )
        } catch (e: Exception) {
            return null
        }
    }

    suspend fun installModule(zipPath: String): AppResult<MagiskModule> {
        return withContext(Dispatchers.IO) {
            try {
                val tempDir = "/data/local/tmp/magisk_install_${System.currentTimeMillis()}"
                rootShell.executeCommand("mkdir -p '$tempDir'")

                val escapedZip = zipPath.replace("'", "'\\''")
                val escapedTemp = tempDir.replace("'", "'\\''")
                val unzipAppResult = rootShell.executeCommandWithExitCode("unzip -o '$escapedZip' -d '$escapedTemp'")
                if (unzipAppResult.first != 0) {
                    return@withContext AppResult.failure(Exception("Failed to extract module zip"))
                }

                val modulePropPath = "$tempDir/module.prop"
                val propCheck = rootShell.executeCommandWithExitCode("test -f '$modulePropPath' && echo ok")
                if (propCheck.first != 0) {
                    return@withContext AppResult.failure(Exception("Invalid module: module.prop not found"))
                }

                val module = parseModule(tempDir, "")
                if (module == null) {
                    return@withContext AppResult.failure(Exception("Failed to parse module.prop"))
                }

                val moduleDir = "$MAGISK_PATH/${module.id}"
                val escapedModuleDir = moduleDir.replace("'", "'\\''")
                val escapedTempDir = tempDir.replace("'", "'\\''")

                rootShell.executeCommand("rm -rf '$escapedModuleDir'")
                rootShell.executeCommand("mv '$escapedTempDir' '$escapedModuleDir'")
                rootShell.executeCommand("chmod -R 755 '$escapedModuleDir'")
                rootShell.executeCommand("chcon -R u:object_r:magisk_file:s0 '$escapedModuleDir'")

                rootShell.executeCommand("$MAGISK_BIN --install-module '$escapedModuleDir'")

                val installedModule = module.copy(
                    isInstalled = true,
                    isEnabled = true,
                    installPath = moduleDir,
                    installDate = System.currentTimeMillis()
                )

                AppResult.success(installedModule)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun uninstallModule(moduleId: String): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val moduleDir = "$MAGISK_PATH/$moduleId"
                val escapedDir = moduleDir.replace("'", "'\\''")

                rootShell.executeCommand("$MAGISK_BIN --remove-module '$moduleId'")
                rootShell.executeCommand("rm -rf '$escapedDir'")

                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun toggleModule(moduleId: String, enable: Boolean): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val moduleDir = "$MAGISK_PATH/$moduleId"
                val disableFile = "$moduleDir/disable"
                val escapedDisable = disableFile.replace("'", "'\\''")

                if (enable) {
                    rootShell.executeCommand("rm -f '$escapedDisable'")
                } else {
                    rootShell.executeCommand("touch '$escapedDisable'")
                }

                rootShell.executeCommand("$MAGISK_BIN --toggle-module '$moduleId'")

                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun parseModuleZip(zipPath: String): AppResult<MagiskModule> {
        return withContext(Dispatchers.IO) {
            try {
                val tempDir = "/data/local/tmp/magisk_parse_${System.currentTimeMillis()}"
                rootShell.executeCommand("mkdir -p '$tempDir'")

                val escapedZip = zipPath.replace("'", "'\\''")
                val escapedTemp = tempDir.replace("'", "'\\''")
                val result = rootShell.executeCommandWithExitCode("unzip -o '$escapedZip' -d '$escapedTemp'")
                if (result.first != 0) {
                    return@withContext AppResult.failure(Exception("Failed to extract module zip"))
                }

                val module = parseModule(tempDir, "")
                rootShell.executeCommand("rm -rf '$escapedTemp'")

                if (module == null) {
                    return@withContext AppResult.failure(Exception("Failed to parse module"))
                }

                AppResult.success(module.copy(isInstalled = false, isEnabled = false))
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }
}
