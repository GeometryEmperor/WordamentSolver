package com.georgekyvelidis.wordamentsolver.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

@Composable
fun WordamentSolverTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = lightColorScheme(
        // Canvas
        background = AppColors.backgroundBlue,
        onBackground = AppColors.textOnBlue,
        surface = AppColors.backgroundBlue,
        onSurface = AppColors.textOnBlue,

        // Tiles
        surfaceVariant = AppColors.cellWhite,
        onSurfaceVariant = AppColors.cellBorder,
        primaryContainer = AppColors.cellBorder,
        onPrimaryContainer = AppColors.cellWhite,

        // Accents / buttons
        primary = AppColors.buttonSolveContainer,
        onPrimary = AppColors.buttonSolveContent,
        secondary = AppColors.buttonClearContainer,
        onSecondary = AppColors.buttonClearContent,
        tertiary = AppColors.buttonPuzzleContainer,
        onTertiary = AppColors.buttonPuzzleContent,

        // Lines and errors
        outline = AppColors.cellBorder,
        error = AppColors.textErrorOnBlue,
        onError = AppColors.gridFrame,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}