package com.android3105.features.filemanager

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.android3105.core.AppResult
import com.android3105.core.RootShell
import com.android3105.data.model.FileItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FileManagerViewModel(private val rootShell: RootShell) : ViewModel() {

    private val repository = FileManagerRepository(rootShell)

    private val _currentPath = MutableStateFlow<String>("/data/data")
    val currentPath = _currentPath.asStateFlow()

    private val _files = MutableStateFlow<List<FileItem>>(emptyList())
    val files = _files.asStateFlow()

    class Factory(private val rootShell: RootShell) : ViewModelProvider.Factory {
        @Suppress("UNUSED_PARAMETER")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FileManagerViewModel(rootShell) as T
        }
    }

    private val _isLoading = MutableStateFlow<Boolean>(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _selectedFiles = MutableStateFlow<Set<String>>(emptySet())
    val selectedFiles = _selectedFiles.asStateFlow()

    private val _showHidden = MutableStateFlow<Boolean>(false)
    val showHidden = _showHidden.asStateFlow()

    private val _clipboard = MutableStateFlow<ClipboardState?>(null)
    val clipboard = _clipboard.asStateFlow()

    init {
        loadCurrentDirectory()
    }

    fun loadCurrentDirectory() {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repository.listFiles(_currentPath.value, _showHidden.value)
            _isLoading.value = false
            when (result) {
                is AppResult.Success -> _files.value = result.data
                is AppResult.Failure -> _error.value = result.exception.message ?: "Failed to load directory"
            }
        }
    }

    fun navigateTo(path: String) {
        _currentPath.value = path
        _selectedFiles.value = emptySet()
        loadCurrentDirectory()
    }

    fun navigateUp() {
        val current = _currentPath.value
        if (current != "/") {
            val parent = current.substring(0, current.lastIndexOf('/'))
            navigateTo(if (parent.isEmpty()) "/" else parent)
        }
    }

    fun toggleSelection(path: String) {
        val currentSelection = _selectedFiles.value.toMutableSet()
        if (currentSelection.contains(path)) {
            currentSelection.remove(path)
        } else {
            currentSelection.add(path)
        }
        _selectedFiles.value = currentSelection
    }

    fun selectAll() {
        _selectedFiles.value = _files.value.map { it.path }.toSet()
    }

    fun deselectAll() {
        _selectedFiles.value = emptySet()
    }

    fun copySelected() {
        _clipboard.value = ClipboardState(
            paths = _selectedFiles.value,
            operation = ClipboardOperation.COPY
        )
    }

    fun cutSelected() {
        _clipboard.value = ClipboardState(
            paths = _selectedFiles.value,
            operation = ClipboardOperation.CUT
        )
    }

    fun paste() {
        val state = _clipboard.value ?: return
        val destDir = _currentPath.value

        viewModelScope.launch {
            _isLoading.value = true
            for (srcPath in state.paths) {
                val fileName = srcPath.substringAfterLast('/')
                val destPath = if (destDir.endsWith("/")) "$destDir$fileName" else "$destDir/$fileName"

                val result = when (state.operation) {
                    ClipboardOperation.COPY -> repository.copyFile(srcPath, destPath)
                    ClipboardOperation.CUT -> repository.moveFile(srcPath, destPath)
                }

                if (result is AppResult.Failure) {
                    _error.value = "Failed to ${state.operation.name.lowercase()} $fileName: ${result.exception.message}"
                }
            }
            if (state.operation == ClipboardOperation.CUT) {
                _clipboard.value = null
            }
            _selectedFiles.value = emptySet()
            _isLoading.value = false
            loadCurrentDirectory()
        }
    }

    fun deleteSelected() {
        val paths = _selectedFiles.value
        viewModelScope.launch {
            _isLoading.value = true
            for (path in paths) {
                val result = repository.deleteFile(path)
                if (result is AppResult.Failure) {
                    _error.value = "Failed to delete: ${result.exception.message}"
                }
            }
            _selectedFiles.value = emptySet()
            _isLoading.value = false
            loadCurrentDirectory()
        }
    }

    fun createDirectory(name: String) {
        val path = if (_currentPath.value.endsWith("/")) "${_currentPath.value}$name" else "${_currentPath.value}/$name"
        viewModelScope.launch {
            val result = repository.createDirectory(path)
            if (result is AppResult.Failure) {
                _error.value = "Failed to create directory: ${result.exception.message}"
            } else {
                loadCurrentDirectory()
            }
        }
    }

    fun toggleHidden() {
        _showHidden.value = !_showHidden.value
        loadCurrentDirectory()
    }

    fun refresh() {
        loadCurrentDirectory()
    }

    fun clearError() {
        _error.value = null
    }
}

data class ClipboardState(
    val paths: Set<String>,
    val operation: ClipboardOperation
)

enum class ClipboardOperation {
    COPY, CUT
}
