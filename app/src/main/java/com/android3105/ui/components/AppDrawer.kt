package com.android3105.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android3105.ui.screens.Screen
import com.android3105.ui.theme.Theme

@Composable
fun AppDrawer(
    currentScreen: Screen,
    onScreenClick: (Screen) -> Unit,
    isRootAvailable: Boolean,
    isMagiskInstalled: Boolean
) {
    val screens = listOf(
        Screen.HOME,
        Screen.FILE_MANAGER,
        Screen.BUILD_PROP,
        Screen.MAGISK,
        Screen.SETTINGS
    )

    val icons = mapOf<Screen, String>(
        Screen.HOME to "🏠",
        Screen.FILE_MANAGER to "📁",
        Screen.BUILD_PROP to "⚙️",
        Screen.MAGISK to "📦",
        Screen.SETTINGS to "🔧"
    )

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    "Android3105",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Root Toolkit",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusItem("Root", isRootAvailable)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
                    StatusItem("Magisk", isMagiskInstalled)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            screens.forEach { screen ->
                val selected = screen == currentScreen
                val icon = icons[screen] ?: "🔄"
                val available = when (screen) {
                    Screen.MAGISK -> isMagiskInstalled
                    Screen.FILE_MANAGER, Screen.BUILD_PROP -> isRootAvailable
                    else -> true
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 16.dp)
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable { if (available) onScreenClick(screen) }
                ) {
                    Text(
                        text = icon,
                        fontSize = 24.sp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        screen.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    if (!available) {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.fillMaxWidth())
                        Text(
                            "Requires Root",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Divider(modifier = Modifier.padding(horizontal = 16.dp))

        Text(
            "Android3105 v1.0.0",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun StatusItem(label: String, available: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(if (available) Color.Green else Color.Red)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}