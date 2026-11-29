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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android3105.ui.screens.Screen
import com.android3105.ui.theme.Theme

@Composable
fun HomeScreen(
    isRootAvailable: Boolean,
    isMagiskInstalled: Boolean,
    onNavigate: (Screen) -> Unit
) {
    val features = listOf(
        FeatureItem("File Manager", "Browse /data/data with root", "📁", Screen.FILE_MANAGER, isRootAvailable),
        FeatureItem("Build Prop", "Edit system properties", "⚙️", Screen.BUILD_PROP, isRootAvailable),
        FeatureItem("Magisk Modules", "Manage Magisk modules", "📦", Screen.MAGISK, isMagiskInstalled),
        FeatureItem("Settings", "Configure the app", "🔧", Screen.SETTINGS, true)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("System Status", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusItem("Root Access", isRootAvailable)
                    StatusItem("Magisk", isMagiskInstalled)
                }
            }
        }

        // Features Grid
        Text("Features", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(features) { feature ->
                FeatureCard(feature = feature, onClick = { onNavigate(feature.screen) })
            }
        }
    }
}

@Composable
fun StatusItem(label: String, available: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(12.dp).background(if (available) Color.Green else Color.Red)
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

data class FeatureItem(
    val title: String,
    val description: String,
    val icon: String,
    val screen: Screen,
    val available: Boolean
)

@Composable
fun FeatureCard(
    feature: FeatureItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .graphicsLayer { alpha = if (feature.available) 1f else 0.5f }
            .fillMaxWidth()
            .clickable { if (feature.available) onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row {
                Text(text = feature.icon, fontSize = 28.sp)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                Text(
                    feature.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                feature.description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
            )
            if (!feature.available) {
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