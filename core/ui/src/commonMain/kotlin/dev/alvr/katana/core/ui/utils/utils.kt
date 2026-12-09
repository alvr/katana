package dev.alvr.katana.core.ui.utils

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun isLandscape(): Boolean {
    val windowSizeClass = calculateWindowSizeClass()

    return remember(windowSizeClass.widthSizeClass, windowSizeClass.heightSizeClass) {
        val isExpanded = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
        val isMedium =
            windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium &&
                windowSizeClass.heightSizeClass == WindowHeightSizeClass.Compact

        isExpanded || isMedium
    }
}

@Composable fun rememberSnackbarHostState() = remember { SnackbarHostState() }

@Composable internal expect fun calculateWindowSizeClass(): WindowSizeClass
