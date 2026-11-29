package com.android3105.features.magisk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.android3105.core.AppResult
import com.android3105.core.RootShell
import com.android3105.data.model.MagiskModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MagiskViewModel(private val rootShell: RootShell) : ViewModel() {

    private val repository = MagiskRepository(rootShell)

    private val _modules = MutableStateFlow<List<MagiskModule>>(emptyList())
    val modules = _modules.asStateFlow()

    private val _isLoading = MutableStateFlow<Boolean>(false)
    val isLoading = _isLoading.asStateFlow()

    class Factory(private val rootShell: RootShell) : ViewModelProvider.Factory {
        @Suppress("UNUSED_PARAMETER")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MagiskViewModel(rootShell) as T
        }
    }

    private val _isInstalling = MutableStateFlow<Boolean>(false)
    val isInstalling = _isInstalling.asStateFlow()

    private val _installProgress = MutableStateFlow<String>("")
    val installProgress = _installProgress.asStateFlow()

    private val _magiskVersion = MutableStateFlow<String?>(null)
    val magiskVersion = _magiskVersion.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        checkMagisk()
    }

    fun checkMagisk() {
        viewModelScope.launch {
            val installedAppResult = repository.isMagiskInstalled()
            when (installedAppResult) {
                is AppResult.Success -> {
                    if (installedAppResult.data) {
                        val versionAppResult = repository.getMagiskVersion()
                        when (versionAppResult) {
                            is AppResult.Success -> _magiskVersion.value = versionAppResult.data
                            is AppResult.Failure -> _magiskVersion.value = "Unknown"
                        }
                        loadModules()
                    } else {
                        _error.value = "Magisk not installed"
                    }
                }
                is AppResult.Failure -> _error.value = "Failed to check Magisk: ${installedAppResult.exception.message}"
            }
        }
    }

    fun loadModules() {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repository.listInstalledModules()
            _isLoading.value = false
            when (result) {
                is AppResult.Success -> _modules.value = result.data
                is AppResult.Failure -> _error.value = result.exception.message ?: "Failed to load modules"
            }
        }
    }

    fun installModule(zipPath: String) {
        _isInstalling.value = true
        _installProgress.value = "Extracting module..."
        _error.value = null

        viewModelScope.launch {
            val result = repository.installModule(zipPath)
            _isInstalling.value = false
            when (result) {
                is AppResult.Success -> {
                    _installProgress.value = "Module installed: ${result.data.name}"
                    loadModules()
                }
                is AppResult.Failure -> {
                    _error.value = "Install failed: ${result.exception.message}"
                    _installProgress.value = "Failed"
                }
            }
        }
    }

    fun uninstallModule(moduleId: String) {
        viewModelScope.launch {
            val result = repository.uninstallModule(moduleId)
            when (result) {
                is AppResult.Success -> {
                    loadModules()
                }
                is AppResult.Failure -> _error.value = "Uninstall failed: ${result.exception.message}"
            }
        }
    }

    fun toggleModule(moduleId: String, enable: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleModule(moduleId, enable)
            when (result) {
                is AppResult.Success -> loadModules()
                is AppResult.Failure -> _error.value = "${if (enable) "Enable" else "Disable"} failed: ${result.exception.message}"
            }
        }
    }

    suspend fun parseModuleZip(zipPath: String): AppResult<MagiskModule> {
        return repository.parseModuleZip(zipPath)
    }

    fun clearError() {
        _error.value = null
    }
}
