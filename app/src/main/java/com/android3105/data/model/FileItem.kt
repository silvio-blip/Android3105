package com.android3105.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FileItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long,
    val permissions: String,
    val owner: String,
    val group: String,
    val isHidden: Boolean = false
) {
    val extension: String?
        get() = if (!isDirectory) {
            val idx = name.lastIndexOf('.')
            if (idx > 0) name.substring(idx + 1).lowercase() else null
        } else null

    val isApk: Boolean
        get() = extension == "apk"

    val isZip: Boolean
        get() = extension == "zip"

    val isImage: Boolean
        get() = extension?.let { it in setOf("png", "jpg", "jpeg", "gif", "webp", "bmp") } == true

    val isText: Boolean
        get() = extension?.let { it in setOf("txt", "json", "xml", "properties", "conf", "cfg", "ini", "log", "md", "kt", "java", "xml", "gradle", "sh", "py", "js", "ts", "html", "css") } == true

    val formattedSize: String
        get() = when {
            size < 1024 -> "${size} B"
            size < 1024 * 1024 -> String.format("%.1f KB", size / 1024.0)
            size < 1024 * 1024 * 1024 -> String.format("%.1f MB", size / (1024.0 * 1024.0))
            else -> String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0))
        }

    val formattedDate: String
        get() = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(lastModified))
}
