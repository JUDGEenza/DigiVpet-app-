package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DigiviceDarkColorScheme = darkColorScheme(
    primary = DigiviceAmber,
    onPrimary = DigiviceBg,
    primaryContainer = DigiviceSurfaceVariant,
    onPrimaryContainer = DigiviceAmber,
    secondary = DigiviceCyan,
    onSecondary = DigiviceBg,
    secondaryContainer = DigiviceSurfaceVariant,
    onSecondaryContainer = DigiviceCyan,
    tertiary = DigiviceEmerald,
    onTertiary = DigiviceBg,
    background = DigiviceBg,
    onBackground = DigiviceOnDark,
    surface = DigiviceSurface,
    onSurface = DigiviceOnDark,
    surfaceVariant = DigiviceSurfaceVariant,
    onSurfaceVariant = DigiviceMuted,
    error = DigiviceCrimson,
    onError = DigiviceOnDark,
    outline = DigiviceMuted
)

@Composable
fun DigiVPetTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DigiviceDarkColorScheme,
        typography = Typography,
        content = content
    )
}
