package com.android3105.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    primaryContainer = Color(0xFF312E81),
    secondary = Color(0xFF22D3EE),
    secondaryContainer = Color(0xFF164E63),
    tertiary = Color(0xFFF472B6),
    tertiaryContainer = Color(0xFF781E4F),
    background = Color(0xFF0F0F12),
    surface = Color(0xFF1E1E24),
    surfaceVariant = Color(0xFF2A2A32),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF7F1D1D),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFFE0E7FF),
    onSecondary = Color(0xFF000000),
    onSecondaryContainer = Color(0xFFCFFAFE),
    onBackground = Color(0xFFF3F4F6),
    onSurface = Color(0xFFF3F4F6),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFFFECACA),
    outline = Color(0xFF3F3F46),
    outlineVariant = Color(0xFF52525B),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFF3F4F6),
    inverseOnSurface = Color(0xFF1E1E24),
    inversePrimary = Color(0xFF4F46E5),
    surfaceTint = Color(0xFF818CF8)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    primaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF0891B2),
    secondaryContainer = Color(0xFFCFFAFE),
    tertiary = Color(0xFFDB2777),
    tertiaryContainer = Color(0xFFFCE7F3),
    background = Color(0xFFF9FAFB),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF1F5F9),
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEF2F2),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF312E81),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF164E63),
    onBackground = Color(0xFF1F2937),
    onSurface = Color(0xFF1F2937),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFFDC2626),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF1E1E24),
    inverseOnSurface = Color(0xFFF3F4F6),
    inversePrimary = Color(0xFF818CF8),
    surfaceTint = Color(0xFF4F46E5)
)

@Composable
fun Theme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
