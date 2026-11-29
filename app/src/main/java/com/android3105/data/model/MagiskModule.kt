package com.android3105.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "magisk_modules")
@Serializable
data class MagiskModule(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val versionCode: Int,
    val author: String?,
    val description: String?,
    val license: String?,
    val minMagisk: Int,
    val supportUrl: String?,
    val isInstalled: Boolean = false,
    val isEnabled: Boolean = false,
    val installPath: String? = null,
    val installDate: Long = 0,
    val updateAvailable: Boolean = false,
    val latestVersion: String? = null
)
