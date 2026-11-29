package com.android3105.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.minWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android3105.data.model.FileItem
import com.android3105.features.filemanager.FileManagerViewModel
import com.android3105.ui.theme.Theme

@Composable
fun FileManagerScreen(viewModel: FileManagerViewModel) {
    var searchQuery by remember { mutableStateOf("") }

    val files by viewModel.files.collectAsStateWithLifecycle(initialValue = emptyList())
    val currentPath by viewModel.currentPath.collectAsStateWithLifecycle(initialValue = "/data/data")
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle(initialValue = false)
    val error by viewModel.error.collectAsStateWithLifecycle(initialValue = null)
    val selectedFiles by viewModel.selectedFiles.collectAsStateWithLifecycle(initialValue = emptySet())
    val showHidden by viewModel.showHidden.collectAsStateWithLifecycle(initialValue = false)
    val clipboard by viewModel.clipboard.collectAsStateWithLifecycle(initialValue = null)

    val filteredFiles = remember(files, searchQuery) {
        if (searchQuery.isBlank()) files else files.filter { it.name.lowercase().contains(searchQuery.lowercase()) }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = { Text(currentPath, fontSize = 18.sp, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis) },
            navigationIcon = {
                if (currentPath != "/data/data") {
                    androidx.compose.material3.IconButton(onClick = { viewModel.navigateUp() }) {
                        Text(text = "⬅️", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            },
            actions = {
                androidx.compose.material3.IconButton(onClick = { viewModel.refresh() }, enabled = !isLoading) {
                    Text(text = "🔄", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                androidx.compose.material3.IconButton(onClick = { viewModel.toggleHidden() }) {
                    Text(text = if (showHidden) "🙈" else "👁️", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search files...") },
                leadingIcon = { Text(text = "🔍", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        error?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(16.dp)
            ) {
                Text(msg, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }

        clipboard?.let { state ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${state.operation.name} ${state.paths.size} item(s)", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    if (state.operation.name == "COPY" || state.operation.name == "CUT") {
                        Button(onClick = { viewModel.paste() }) {
                            Text("Paste Here")
                        }
                    }
                }
            }
        }

        if (filteredFiles.isEmpty() && !isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "📁", fontSize = 48.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Empty Directory", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredFiles) { file ->
                        FileRow(
                            file = file,
                            isSelected = selectedFiles.contains(file.path),
                            onClick = { viewModel.toggleSelection(file.path) },
                            onLongClick = { viewModel.toggleSelection(file.path) }
                        )
                    }
                }
            }
        }

        if (selectedFiles.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${selectedFiles.size} selected", color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Button(onClick = { viewModel.copySelected() }) { Text("Copy") }
                    Button(onClick = { viewModel.cutSelected() }) { Text("Cut") }
                    Button(onClick = { viewModel.deleteSelected() }) { Text("Delete") }
                }
            }
        }
    }
}

@Composable
fun FileRow(
    file: FileItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp)
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest)
            .combinedClickable(
                onClick = { onClick() },
                onLongClick = { onLongClick() }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (file.isDirectory) "📁" else "📄",
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f).minWidth(0.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    file.name,
                    fontSize = 16.sp,
                    fontWeight = if (file.isDirectory) FontWeight.Medium else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                Text(
                    "${if (file.isDirectory) "DIR" else formatSize(file.size)}  •  ${file.permissions}  ${file.owner}:${file.group}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Text(text = "✓", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

fun formatSize(size: Long): String {
    return when {
        size < 1024 -> "${size}B"
        size < 1024 * 1024 -> String.format("%.1f KB", size / 1024.0)
        size < 1024 * 1024 * 1024 -> String.format("%.1f MB", size / (1024.0 * 1024.0))
        else -> String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0))
    }
}