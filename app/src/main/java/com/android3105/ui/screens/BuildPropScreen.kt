package com.android3105.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android3105.data.model.BuildPropEntry
import com.android3105.features.buildprop.BuildPropViewModel
import com.android3105.ui.theme.Theme

@Composable
fun BuildPropScreen(viewModel: BuildPropViewModel) {
    var searchQuery by remember { mutableStateOf("") }

    val entries by viewModel.entries.collectAsStateWithLifecycle(initialValue = emptyList())
    val filteredEntries by viewModel.filteredEntries.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedFile by viewModel.selectedFile.collectAsStateWithLifecycle(initialValue = "/system/build.prop")
    val availableFiles by viewModel.availableFiles.collectAsStateWithLifecycle(initialValue = emptyList())
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle(initialValue = false)
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle(initialValue = false)
    val error by viewModel.error.collectAsStateWithLifecycle(initialValue = null)
    val backupPath by viewModel.backupPath.collectAsStateWithLifecycle(initialValue = null)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = { Text("Build Prop Editor", fontSize = 20.sp) },
            actions = {
                androidx.compose.material3.IconButton(onClick = { viewModel.createBackup() }, enabled = !isLoading && !isSaving) {
                    Text(text = "📋", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                androidx.compose.material3.IconButton(onClick = { viewModel.saveChanges() }, enabled = !isLoading && !isSaving) {
                    Text(text = "💾", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                androidx.compose.material3.IconButton(onClick = { viewModel.loadBuildProp() }, enabled = !isLoading) {
                    Text(text = "🔄", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        if (availableFiles.size > 1) {
            Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                Button(onClick = { /* show file picker */ }) {
                    Row {
                        Text(text = "⚙️", fontSize = 20.sp)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(selectedFile, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Box(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            TextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search properties...") },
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
                    .background(if (msg.contains("Saved") || msg.contains("Backup")) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer)
                    .padding(16.dp)
            ) {
                Text(msg, color = if (msg.contains("Saved") || msg.contains("Backup")) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer)
            }
        }

        if (isLoading && filteredEntries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        } else if (filteredEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "⚙️", fontSize = 48.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("No properties found", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp).weight(1f)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredEntries) { entry ->
                        if (entry.key.isEmpty() && entry.comment != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
                            ) {
                                Text(
                                    entry.comment!!,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            PropertyRow(entry = entry, onValueChange = { newValue -> viewModel.updateEntry(entry, newValue) })
                        }
                    }
                }
            }
        }

        if (isSaving) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun PropertyRow(entry: BuildPropEntry, onValueChange: (String) -> Unit) {
    var editMode by remember { mutableStateOf(false) }
    var editValue by remember { mutableStateOf(entry.value) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f).minWidth(0.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (editMode) {
                    androidx.compose.material3.TextField(
                        value = editValue,
                        onValueChange = { editValue = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(entry.key, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    )
                } else {
                    Text(entry.key, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    Text(entry.value, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                }
            }
            if (entry.comment != null) {
                Text(entry.comment!!, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(100.dp))
            }
            if (editMode) {
                androidx.compose.material3.IconButton(onClick = { onValueChange(editValue); editMode = false }) {
                    Text(text = "💾", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            } else {
                androidx.compose.material3.IconButton(onClick = { editMode = true }) {
                    Text(text = "✏️", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}