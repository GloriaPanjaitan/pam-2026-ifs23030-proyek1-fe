package org.delcom.blog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = BlackPrimary,
    secondary = GoldDark,
    onSecondary = BlackPrimary,
    background = BlackPrimary,
    onBackground = TextPrimary,
    surface = BlackCard,
    onSurface = TextPrimary,
    surfaceVariant = BlackSurface,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
)

private val LightColorScheme = lightColorScheme(
    primary = Gold,
    onPrimary = BlackPrimary,
    secondary = GoldDark,
    onSecondary = BlackPrimary,
    background = TextPrimary,
    onBackground = BlackPrimary,
    surface = TextPrimary,
    onSurface = BlackPrimary,
    error = ErrorRed,
)

@Composable
fun BlogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}