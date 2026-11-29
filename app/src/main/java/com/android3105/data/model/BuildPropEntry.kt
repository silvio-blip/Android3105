package com.android3105.data.model

import kotlinx.serialization.Serializable

@Serializable
data class BuildPropEntry(
    val key: String,
    val value: String,
    val comment: String? = null,
    val isSystem: Boolean = false
) {
    companion object {
        val COMMON_PROPS = mapOf(
            "ro.product.model" to "Device Model",
            "ro.product.brand" to "Brand",
            "ro.product.name" to "Product Name",
            "ro.product.device" to "Device",
            "ro.product.manufacturer" to "Manufacturer",
            "ro.build.fingerprint" to "Build Fingerprint",
            "ro.build.version.sdk" to "SDK Version",
            "ro.build.version.release" to "Android Version",
            "ro.build.version.security_patch" to "Security Patch",
            "ro.build.type" to "Build Type",
            "ro.build.tags" to "Build Tags",
            "ro.build.user" to "Build User",
            "ro.build.host" to "Build Host",
            "ro.build.date" to "Build Date",
            "ro.build.description" to "Build Description",
            "ro.product.cpu.abi" to "Primary ABI",
            "ro.product.cpu.abilist" to "ABI List",
            "ro.hardware" to "Hardware",
            "ro.revision" to "Revision",
            "ro.serialno" to "Serial Number",
            "ro.bootloader" to "Bootloader",
            "ro.baseband" to "Baseband",
            "ro.carrier" to "Carrier",
            "ro.product.locale" to "Locale",
            "ro.product.locale.region" to "Region",
            "persist.sys.locale" to "System Locale",
            "persist.sys.timezone" to "Timezone",
            "dalvik.vm.heapsize" to "Dalvik Heap Size",
            "dalvik.vm.heapgrowthlimit" to "Dalvik Heap Growth Limit",
            "debug.composition.type" to "Composition Type",
            "debug.egl.hw" to "EGL Hardware",
            "debug.sf.hw" to "SF Hardware",
            "debug.gralloc.enable_fb_ubwc" to "Gralloc UBWC",
            "ro.sf.lcd_density" to "LCD Density",
            "ro.vendor.extension_library" to "Vendor Extension Library",
            "persist.vendor.radio.apm_sim_not_pwdn" to "Radio APM SIM",
            "ro.config.ringtone" to "Default Ringtone",
            "ro.config.notification_sound" to "Notification Sound",
            "ro.config.alarm_alert" to "Alarm Alert",
            "ro.com.android.dataroaming" to "Data Roaming",
            "ro.com.android.dateformat" to "Date Format",
            "ro.url.legal" to "Legal URL",
            "ro.url.legal.android_privacy" to "Privacy URL",
            "ro.setupwizard.mode" to "Setup Wizard Mode",
            "ro.setupwizard.rotation_locked" to "Setup Wizard Rotation",
            "ro.storage_manager.enabled" to "Storage Manager",
            "ro.sys.fw.dex2oat_thread_count" to "Dex2oat Threads",
            "ro.sys.fw.use_trim_settings" to "Trim Settings",
            "ro.zram.mark_idle_delay_mins" to "ZRAM Idle Delay",
            "ro.config.max_starting_bg" to "Max Starting Background",
            "ro.config.max_starting_fg" to "Max Starting Foreground"
        )
    }
}
