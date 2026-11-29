package com.android3105.features.filemanager

import com.android3105.core.AppResult
import com.android3105.core.RootShell
import com.android3105.data.model.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FileManagerRepository(private val rootShell: RootShell) {

    private val ROOT_PATH = "/data/data"
    private val SYSTEM_PATH = "/system"
    private val VENDOR_PATH = "/vendor"

    suspend fun listFiles(path: String = ROOT_PATH, showHidden: Boolean = false): AppResult<List<FileItem>> {
        return withContext(Dispatchers.IO) {
            try {
                if (!rootShell.isAvailable()) {
                    return@withContext AppResult.failure(Exception("Root access not available"))
                }

                val escapedPath = path.replace("'", "'\\''")
                val command = "ls -la '$escapedPath'"
                val output = rootShell.executeCommand(command)

                val items = parseLsOutput(output, path, showHidden)
                AppResult.success(items)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    private fun parseLsOutput(output: String, basePath: String, showHidden: Boolean): List<FileItem> {
        val items = mutableListOf<FileItem>()
        val lines = output.lines()

        for (line in lines) {
            if (line.startsWith("total ") || line.trim().isEmpty()) continue

            val parts = line.split("\\s+".toRegex()).toList()
            if (parts.size < 9) continue

            val permissions = parts[0]
            val links = parts[1]
            val owner = parts[2]
            val group = parts[3]
            val size = parts[4].toLongOrNull() ?: 0L
            val month = parts[5]
            val day = parts[6]
            val timeOrYear = parts[7]
            val name = parts.drop(8).joinToString(" ")

            if (name == "." || name == "..") continue
            if (!showHidden && name.startsWith(".")) continue

            val isDirectory = permissions.startsWith("d")
            val isLink = permissions.startsWith("l")

            val fullPath = if (basePath.endsWith("/")) "$basePath$name" else "$basePath/$name"
            val lastModified = parseDate(month, day, timeOrYear)

            items.add(FileItem(
                path = fullPath,
                name = name,
                isDirectory = isDirectory || isLink,
                size = if (isDirectory) 0 else size,
                lastModified = lastModified,
                permissions = permissions,
                owner = owner,
                group = group,
                isHidden = name.startsWith(".")
            ))
        }

        return items.sortedWith(compareByDescending<FileItem> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    private fun parseDate(month: String, day: String, timeOrYear: String): Long {
        val calendar = java.util.Calendar.getInstance()
        val monthNum = when (month.uppercase()) {
            "JAN" -> 0; "FEB" -> 1; "MAR" -> 2; "APR" -> 3
            "MAY" -> 4; "JUN" -> 5; "JUL" -> 6; "AUG" -> 7
            "SEP" -> 8; "OCT" -> 9; "NOV" -> 10; "DEC" -> 11
            else -> calendar.get(java.util.Calendar.MONTH)
        }
        calendar.set(java.util.Calendar.MONTH, monthNum)
        calendar.set(java.util.Calendar.DAY_OF_MONTH, day.toIntOrNull() ?: 1)

        if (timeOrYear.contains(":")) {
            val parts = timeOrYear.split(":")
            calendar.set(java.util.Calendar.HOUR_OF_DAY, parts[0].toIntOrNull() ?: 0)
            calendar.set(java.util.Calendar.MINUTE, parts[1].toIntOrNull() ?: 0)
            calendar.set(java.util.Calendar.YEAR, calendar.get(java.util.Calendar.YEAR))
        } else {
            calendar.set(java.util.Calendar.YEAR, timeOrYear.toIntOrNull() ?: calendar.get(java.util.Calendar.YEAR))
            calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
            calendar.set(java.util.Calendar.MINUTE, 0)
        }

        return calendar.timeInMillis
    }

    suspend fun copyFile(src: String, dest: String): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedSrc = src.replace("'", "'\\''")
                val escapedDest = dest.replace("'", "'\\''")
                val command = "cp -r '$escapedSrc' '$escapedDest'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun moveFile(src: String, dest: String): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedSrc = src.replace("'", "'\\''")
                val escapedDest = dest.replace("'", "'\\''")
                val command = "mv '$escapedSrc' '$escapedDest'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun deleteFile(path: String): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val command = "rm -rf '$escapedPath'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun createDirectory(path: String): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val command = "mkdir -p '$escapedPath'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun readFile(path: String): AppResult<String> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val command = "cat '$escapedPath'"
                val content = rootShell.executeCommand(command)
                AppResult.success(content)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun writeFile(path: String, content: String): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val escapedContent = content.replace("'", "'\\''").replace("\$", "\\\$").replace("\"", "\\\"")
                val command = "cat > '$escapedPath' << 'EOF'\n$escapedContent\nEOF"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun setPermissions(path: String, permissions: String): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val command = "chmod $permissions '$escapedPath'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun setOwner(path: String, owner: String, group: String? = null): AppResult<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val groupPart = group?.let { ":$it" } ?: ""
                val command = "chown $owner$groupPart '$escapedPath'"
                rootShell.executeCommand(command)
                AppResult.success(Unit)
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    suspend fun getFileInfo(path: String): AppResult<FileItem> {
        return withContext(Dispatchers.IO) {
            try {
                val escapedPath = path.replace("'", "'\\''")
                val command = "ls -la '$escapedPath'"
                val output = rootShell.executeCommand(command)
                val lines = output.lines().filter { !it.startsWith("total ") && it.trim().isNotEmpty() }
                if (lines.isNotEmpty()) {
                    val items = parseLsOutput(output, "/", true)
                    AppResult.success(items.firstOrNull() ?: throw Exception("File not found"))
                } else {
                    AppResult.failure(Exception("File not found"))
                }
            } catch (e: Exception) {
                AppResult.failure(e)
            }
        }
    }

    fun getRootPaths(): List<String> {
        return listOf(ROOT_PATH, SYSTEM_PATH, VENDOR_PATH)
    }
}
