package com.android3105.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.android3105.core.Android3105App
import com.android3105.core.RootShell
import com.android3105.features.filemanager.FileManagerViewModel
import com.android3105.features.buildprop.BuildPropViewModel
import com.android3105.features.magisk.MagiskViewModel
import com.android3105.ui.components.AppDrawer
import com.android3105.ui.components.AppTopBar
import com.android3105.ui.theme.Theme
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

class MainActivity : ComponentActivity() {

    private val rootShell: RootShell by lazy { Android3105App.getInstance().rootShell }

    private val fileManagerViewModel: FileManagerViewModel by viewModels {
        FileManagerViewModel.Factory(rootShell)
    }
    private val buildPropViewModel: BuildPropViewModel by viewModels {
        BuildPropViewModel.Factory(rootShell)
    }
    private val magiskViewModel: MagiskViewModel by viewModels {
        MagiskViewModel.Factory(rootShell)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Theme {
                MainScreen(
                    fileManagerViewModel = fileManagerViewModel,
                    buildPropViewModel = buildPropViewModel,
                    magiskViewModel = magiskViewModel,
                    rootShell = rootShell
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    fileManagerViewModel: FileManagerViewModel,
    buildPropViewModel: BuildPropViewModel,
    magiskViewModel: MagiskViewModel,
    rootShell: RootShell
) {
    val scope = rememberCoroutineScope()
    val isRootAvailable = rootShell.isAvailable()
    val isMagiskInstalled = rootShell.isMagiskInstalled()

    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var drawerOpen by remember { mutableStateOf(false) }
    val drawerWidth = 280.dp
    val drawerOffsetX by remember { mutableStateOf(-drawerWidth.value) }
    val targetOffsetX = if (drawerOpen) 0f else -drawerWidth.value
    val animatedOffsetX by animateFloatAsState(targetOffsetX, animationSpec = tween(250))

    Scaffold(
        topBar = {
            AppTopBar(
                title = currentScreen.title,
                onMenuClick = { drawerOpen = true }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Main content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (currentScreen) {
                    Screen.HOME -> HomeScreen(
                        isRootAvailable = isRootAvailable,
                        isMagiskInstalled = isMagiskInstalled,
                        onNavigate = { screen ->
                            currentScreen = screen
                            drawerOpen = false
                        }
                    )
                    Screen.FILE_MANAGER -> FileManagerScreen(viewModel = fileManagerViewModel)
                    Screen.BUILD_PROP -> BuildPropScreen(viewModel = buildPropViewModel)
                    Screen.MAGISK -> MagiskScreen(viewModel = magiskViewModel)
                    Screen.SETTINGS -> SettingsScreen()
                }
            }

            // Drawer overlay
            if (drawerOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .clickable { drawerOpen = false }
                )
            }

            // Drawer
            Box(
                modifier = Modifier
                    .width(drawerWidth)
                    .fillMaxHeight()
                    .graphicsLayer { 
                        translationX = animatedOffsetX
                        zIndex = 1f 
                    }
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                AppDrawer(
                    currentScreen = currentScreen,
                    onScreenClick = { screen ->
                        currentScreen = screen
                        drawerOpen = false
                    },
                    isRootAvailable = isRootAvailable,
                    isMagiskInstalled = isMagiskInstalled
                )
            }
        }
    }
}

enum class Screen(val title: String) {
    HOME("Home"),
    FILE_MANAGER("File Manager"),
    BUILD_PROP("Build Prop"),
    MAGISK("Magisk Modules"),
    SETTINGS("Settings")
}