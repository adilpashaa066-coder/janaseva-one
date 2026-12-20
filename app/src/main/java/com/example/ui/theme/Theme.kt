package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JanasevaDarkColorScheme = darkColorScheme(
    primary = GlobalPrimary,
    onPrimary = GlobalOnPrimary,
    primaryContainer = GlobalPrimaryContainer,
    onPrimaryContainer = GlobalOnPrimaryContainer,
    secondary = GlobalSecondary,
    onSecondary = GlobalOnSecondary,
    tertiary = GlobalTertiary,
    onTertiary = GlobalOnTertiary,
    error = GlobalError,
    onError = GlobalOnError,
    background = GlobalBackground,
    onBackground = GlobalOnBackground,
    surface = GlobalSurface,
    onSurface = GlobalOnSurface,
    surfaceVariant = GlobalSurfaceContainer,
    onSurfaceVariant = GlobalOnSurfaceVariant,
    surfaceContainerLowest = GlobalSurfaceLowest,
    surfaceContainerLow = GlobalSurfaceLow,
    surfaceContainer = GlobalSurfaceContainer,
    surfaceContainerHigh = GlobalSurfaceHigh,
    outline = GlobalOutline,
    outlineVariant = GlobalOutlineVariant
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun JanasevaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JanasevaDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
