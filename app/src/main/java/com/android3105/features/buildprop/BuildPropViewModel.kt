package com.android3105.features.buildprop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.android3105.core.AppResult
import com.android3105.core.RootShell
import com.android3105.data.model.BuildPropEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BuildPropViewModel(private val rootShell: RootShell) : ViewModel() {

    private val repository = BuildPropRepository(rootShell)

    private val _entries = MutableStateFlow<List<BuildPropEntry>>(emptyList())
    val entries = _entries.asStateFlow()

    private val _selectedFile = MutableStateFlow<String>("/system/build.prop")
    val selectedFile = _selectedFile.asStateFlow()

    class Factory(private val rootShell: RootShell) : ViewModelProvider.Factory {
        @Suppress("UNUSED_PARAMETER")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BuildPropViewModel(rootShell) as T
        }
    }

    private val _availableFiles = MutableStateFlow<List<String>>(emptyList())
    val availableFiles = _availableFiles.asStateFlow()

    private val _isLoading = MutableStateFlow<Boolean>(false)
    val isLoading = _isLoading.asStateFlow()

    private val _isSaving = MutableStateFlow<Boolean>(false)
    val isSaving = _isSaving.asStateFlow()

    private val _searchQuery = MutableStateFlow<String>("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filteredEntries = MutableStateFlow<List<BuildPropEntry>>(emptyList())
    val filteredEntries = _filteredEntries.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _backupPath = MutableStateFlow<String?>(null)
    val backupPath = _backupPath.asStateFlow()

    init {
        loadAvailableFiles()
    }

    fun loadAvailableFiles() {
        viewModelScope.launch {
            val result = repository.listBuildPropFiles()
            when (result) {
                is AppResult.Success -> {
                    _availableFiles.value = result.data
                    if (result.data.isNotEmpty()) {
                        _selectedFile.value = result.data[0]
                        loadBuildProp()
                    }
                }
                is AppResult.Failure -> _error.value = result.exception.message ?: "Failed to list build.prop files"
            }
        }
    }

    fun loadBuildProp() {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repository.readBuildProp(_selectedFile.value)
            _isLoading.value = false
            when (result) {
                is AppResult.Success -> {
                    _entries.value = result.data
                    applyFilter()
                }
                is AppResult.Failure -> _error.value = result.exception.message ?: "Failed to load build.prop"
            }
        }
    }

    fun selectFile(path: String) {
        _selectedFile.value = path
        _searchQuery.value = ""
        loadBuildProp()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilter()
    }

    private fun applyFilter() {
        val query = _searchQuery.value.lowercase()
        val filtered = if (query.isEmpty()) {
            _entries.value
        } else {
            _entries.value.filter { entry ->
                entry.key.lowercase().contains(query) ||
                entry.value.lowercase().contains(query) ||
                entry.comment?.let { it.lowercase().contains(query) } == true
            }
        }
        _filteredEntries.value = filtered
    }

    fun updateEntry(entry: BuildPropEntry, newValue: String) {
        val index = _entries.value.indexOfFirst { it.key == entry.key }
        if (index >= 0) {
            val updated = _entries.value.toMutableList()
            updated[index] = entry.copy(value = newValue)
            _entries.value = updated
            applyFilter()
        }
    }

    fun addEntry(key: String, value: String, comment: String? = null) {
        if (_entries.value.any { it.key == key }) {
            _error.value = "Property already exists: $key"
            return
        }
        val newEntry = BuildPropEntry(key, value, comment, false)
        _entries.value = _entries.value + newEntry
        applyFilter()
    }

    fun deleteEntry(entry: BuildPropEntry) {
        _entries.value = _entries.value.filter { it.key != entry.key }
        applyFilter()
    }

    fun saveChanges() {
        _isSaving.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repository.backupBuildProp(_selectedFile.value)
            when (result) {
                is AppResult.Success -> {
                    _backupPath.value = result.data
                    val writeAppResult = repository.writeBuildProp(_entries.value.filter { it.key.isNotEmpty() }, _selectedFile.value)
                    when (writeAppResult) {
                        is AppResult.Success -> {
                            _error.value = "Saved successfully. Backup: ${result.data}"
                        }
                        is AppResult.Failure -> {
                            _error.value = "Failed to save: ${writeAppResult.exception.message}"
                            repository.restoreBuildProp(result.data, _selectedFile.value)
                        }
                    }
                }
                is AppResult.Failure -> {
                    _error.value = "Failed to create backup: ${result.exception.message}"
                }
            }
            _isSaving.value = false
        }
    }

    fun createBackup() {
        viewModelScope.launch {
            val result = repository.backupBuildProp(_selectedFile.value)
            when (result) {
                is AppResult.Success -> {
                    _backupPath.value = result.data
                    _error.value = "Backup created: ${result.data}"
                }
                is AppResult.Failure -> _error.value = "Backup failed: ${result.exception.message}"
            }
        }
    }

    fun restoreBackup(backupPath: String) {
        viewModelScope.launch {
            val result = repository.restoreBuildProp(backupPath, _selectedFile.value)
            when (result) {
                is AppResult.Success -> {
                    _error.value = "Restored from backup"
                    loadBuildProp()
                }
                is AppResult.Failure -> _error.value = "Restore failed: ${result.exception.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
