package com.nopal.archivefile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = VaultPrimary,
    secondary = VaultSecondary,
    background = VaultBackgroundDark,
    surface = VaultSurfaceDark,
    onBackground = VaultTextPrimaryDark,
    onSurface = VaultTextPrimaryDark,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = VaultTextSecondaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = VaultPrimary,
    secondary = VaultSecondary,
    background = VaultBackgroundLight,
    surface = VaultSurfaceLight,
    onBackground = VaultTextPrimary,
    onSurface = VaultTextPrimary,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = VaultTextSecondary
)

@Composable
fun ArchiveFileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
