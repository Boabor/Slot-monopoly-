package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MonopolyDarkColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = EmeraldDeep,
    primaryContainer = BrassDark,
    onPrimaryContainer = BrassGlow,
    secondary = CrimsonBright,
    onSecondary = TextOnDark,
    secondaryContainer = CrimsonDark,
    onSecondaryContainer = TextOnDark,
    tertiary = EmeraldBorder,
    onTertiary = TextOnDark,
    background = EmeraldDeep,
    onBackground = TextOnDark,
    surface = EmeraldFelt,
    onSurface = TextOnDark,
    surfaceVariant = EmeraldSurface,
    onSurfaceVariant = TextSecondaryOnDark,
    outline = BrassDark,
    outlineVariant = EmeraldBorder,
    error = CrimsonBright,
    onError = TextOnDark
)

@Composable
fun MonopolySlotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MonopolyDarkColorScheme,
        typography = Typography,
        content = content
    )
}
