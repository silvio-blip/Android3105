package com.android3105.features.buildprop

import com.android3105.core.AppResult
import com.android3105.core.RootShell
import com.android3105.data.model.BuildPropEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BuildPropRepository(private val rootShell: RootShell) {

    private val BUILD_PROP_PATH = "/system/build.prop"
    private val VENDOR_BUILD_PROP = "/vendor/build.prop"
    private val PRODUCT_BUILD_PROP = "/product/build.prop"
    private val SYSTEM_EXT_BUILD_PROP = "/system_ext/build.prop"
    private val ODM_BUILD_PROP = "/odm/build.prop"

    suspend fun readBuildProp(path: String = BUILD_PROP_PATH): AppResult<List<BuildPropEntry>> {
        return withContext(Dispatchers.IO) {
            try {
                if (!rootShell.isAvailable()) {
                    return@withContext AppResult.failure(Exception("Root access required"))
                }

                val escapedPath = path.replace("'", "'\\''")
                val command = "cat '$escapedPath'"
                val output = rootShell.executeCommand(command)

                val entries = parseBuildProp(output, path)
                AppResult.success(entries)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    private fun parseBuildProp(content: String, sourcePath: String): List<BuildPropEntry> {
        val entries = mutableListOf<BuildPropEntry>()
        val lines = content.lines()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                if (trimmed.startsWith("#")) {
                    entries.add(BuildPropEntry("", "", trimmed, true))
                }
                continue
            }

            val eqIndex = trimmed.indexOf('=')
            if (eqIndex > 0) {
                val key = trimmed.substring(0, eqIndex).trim()
                val value = trimmed.substring(eqIndex + 1).trim()
                val description = BuildPropEntry.COMMON_PROPS[key]
                entries.add(BuildPropEntry(key, value, description, true))
            }
        }

        return entries
    }

    suspend fun writeBuildProp(entries: List<BuildPropEntry>, path: String = BUILD_PROP_PATH): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val content = entries.joinToString("\n") { entry ->
                    if (entry.key.isEmpty() && entry.comment != null) {
                        entry.comment
                    } else {
                        "${entry.key}=${entry.value}"
                    }
                }

                val escapedPath = path.replace("'", "'\\''")
                val escapedContent = content.replace("'", "'\\''").replace("\$", "\\\$")
                val command = "cat > '$escapedPath' << 'EOF'\n$escapedContent\nEOF"
                rootShell.executeCommand(command)

                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun backupBuildProp(path: String = BUILD_PROP_PATH): AppResult<String> {
        return withContext(Dispatchers.IO) {
            try {
                val backupPath = "$path.backup_${System.currentTimeMillis()}"
                val escapedPath = path.replace("'", "'\\''")
                val escapedBackup = backupPath.replace("'", "'\\''")
                val command = "cp '$escapedPath' '$escapedBackup'"
                rootShell.executeCommand(command)
                AppResult.success(backupPath)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun restoreBuildProp(backupPath: String, targetPath: String = BUILD_PROP_PATH): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedBackup = backupPath.replace("'", "'\\''")
                val escapedTarget = targetPath.replace("'", "'\\''")
                val command = "cp '$escapedBackup' '$escapedTarget'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun setProperty(key: String, value: String, path: String = BUILD_PROP_PATH): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val escapedKey = key.replace("'", "'\\''")
                val escapedValue = value.replace("'", "'\\''")

                val checkCommand = "grep -q '^$escapedKey=' '$escapedPath'"
                val checkAppResult = rootShell.executeCommandWithExitCode(checkCommand)

                if (checkAppResult.first == 0) {
                    val command = "sed -i 's|^$escapedKey=.*|$escapedKey=$escapedValue|' '$escapedPath'"
                    rootShell.executeCommand(command)
                } else {
                    val command = "echo '$escapedKey=$escapedValue' >> '$escapedPath'"
                    rootShell.executeCommand(command)
                }

                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun deleteProperty(key: String, path: String = BUILD_PROP_PATH): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val escapedKey = key.replace("'", "'\\''")
                val command = "sed -i '/^$escapedKey=/d' '$escapedPath'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun listBuildPropFiles(): AppResult<List<String>> {
        return withContext(Dispatchers.IO) {
            try {
                val paths = listOf(
                    BUILD_PROP_PATH,
                    VENDOR_BUILD_PROP,
                    PRODUCT_BUILD_PROP,
                    SYSTEM_EXT_BUILD_PROP,
                    ODM_BUILD_PROP
                )

                val existing = mutableListOf<String>()
                for (path in paths) {
                    val escapedPath = path.replace("'", "'\\''")
                    val result = rootShell.executeCommandWithExitCode("test -f '$escapedPath' && echo exists")
                    if (result.first == 0) {
                        existing.add(path)
                    }
                }

                AppResult.success(existing)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun getProperty(key: String, path: String = BUILD_PROP_PATH): AppResult<String?> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val escapedKey = key.replace("'", "'\\''")
                val command = "grep '^$escapedKey=' '$escapedPath' | cut -d'=' -f2-"
                val output = rootShell.executeCommand(command)
                AppResult.success(output.takeIf { it.isNotEmpty() })
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }
}
