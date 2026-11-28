package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val NexusShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun NexusOpsTheme(
    accentColor: Color = AccentEmerald,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = NexusBg,
        primaryContainer = accentColor.copy(alpha = 0.16f),
        onPrimaryContainer = accentColor,
        secondary = AccentCyan,
        onSecondary = NexusBg,
        secondaryContainer = AccentCyan.copy(alpha = 0.16f),
        onSecondaryContainer = AccentCyan,
        tertiary = AccentAmber,
        onTertiary = NexusBg,
        background = NexusBg,
        onBackground = NexusTextPrimary,
        surface = NexusCard,
        onSurface = NexusTextPrimary,
        surfaceVariant = NexusCardElevated,
        onSurfaceVariant = NexusTextSecondary,
        outline = NexusBorder,
        outlineVariant = NexusBorderFocused,
        error = StatusDanger,
        onError = NexusTextPrimary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NexusTypography,
        shapes = NexusShapes,
        content = content
    )
}
