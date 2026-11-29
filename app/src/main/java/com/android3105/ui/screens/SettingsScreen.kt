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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android3105.ui.theme.Theme

@Composable
fun SettingsScreen() {
    var themeIndex by remember { mutableStateOf(0) } // 0=System, 1=Light, 2=Dark
    var autoRefresh by remember { mutableStateOf(true) }
    var showHiddenFiles by remember { mutableStateOf(false) }
    var confirmActions by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = { Text("Settings", fontSize = 20.sp) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Appearance
                item {
                    SettingsSection("Appearance") {
                        SettingsRow(
                            title = "Theme",
                            subtitle = "Choose app theme",
                            leadingIcon = "🎨",
                            trailingContent = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    listOf("System Default", "Light", "Dark").forEachIndexed { index, name ->
                                        androidx.compose.material3.Text(
                                            text = name,
                                            color = if (index == themeIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (index == themeIndex) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier
                                                .padding(horizontal = 8.dp)
                                                .fillMaxWidth()
                                                .clickable { themeIndex = index }
                                        )
                                    }
                                }
                            }
                        )
                        SettingsRow(
                            title = "Language",
                            subtitle = "App language",
                            leadingIcon = "🌐",
                            trailingContent = {
                                Text("English", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        )
                    }
                }

                // Behavior
                item {
                    SettingsSection("Behavior") {
                        SettingsRow(
                            title = "Auto Refresh",
                            subtitle = "Automatically refresh lists",
                            leadingIcon = "🔄",
                            trailingContent = {
                                Switch(checked = autoRefresh, onCheckedChange = { autoRefresh = it })
                            }
                        )
                        SettingsRow(
                            title = "Show Hidden Files",
                            subtitle = "Show hidden files in file manager",
                            leadingIcon = "👁️",
                            trailingContent = {
                                Switch(checked = showHiddenFiles, onCheckedChange = { showHiddenFiles = it })
                            }
                        )
                        SettingsRow(
                            title = "Confirm Destructive Actions",
                            subtitle = "Ask before delete/uninstall",
                            leadingIcon = "⚠️",
                            trailingContent = {
                                Switch(checked = confirmActions, onCheckedChange = { confirmActions = it })
                            }
                        )
                    }
                }

                // About
                item {
                    SettingsSection("About") {
                        SettingsRow(
                            title = "Version",
                            subtitle = "1.0.0",
                            leadingIcon = "ℹ️"
                        )
                        SettingsRow(
                            title = "GitHub",
                            subtitle = "View source code",
                            leadingIcon = "💻",
                            onClick = { /* Open GitHub */ }
                        )
                        SettingsRow(
                            title = "Licenses",
                            subtitle = "Open source licenses",
                            leadingIcon = "📄",
                            onClick = { /* Show licenses */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(16.dp, 8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SettingsRow(
    title: String,
    subtitle: String,
    leadingIcon: String,
    trailingContent: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null
) {
    val modifier = if (onClick != null) Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .background(Color.Transparent)
        .clickable { onClick() }
    else Modifier
        .fillMaxWidth()
        .padding(16.dp)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = leadingIcon,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailingContent()
    }
}