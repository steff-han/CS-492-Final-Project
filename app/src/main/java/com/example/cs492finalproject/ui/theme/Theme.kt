package com.example.cs492finalproject.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Basil,
    onPrimary = Color.White,
    primaryContainer = BasilContainer,
    onPrimaryContainer = BasilDeep,
    secondary = Saffron,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = SaffronDeep,
    tertiary = Saffron,
    background = Leaf,
    onBackground = Ink,
    surface = Leaf,
    onSurface = Ink,
    surfaceVariant = Sage,
    onSurfaceVariant = Moss,
    outline = Stone,
    outlineVariant = Lichen,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F2EA),
    surfaceContainer = Color(0xFFEAEDE4),
    surfaceContainerHigh = Color(0xFFE4E7DE),
    surfaceContainerHighest = Color(0xFFDEE2D8),
)

private val DarkColors = darkColorScheme(
    primary = BasilLight,
    onPrimary = Color(0xFF173414),
    primaryContainer = Basil,
    onPrimaryContainer = BasilContainer,
    secondary = SaffronLight,
    onSecondary = Color(0xFF452B00),
    secondaryContainer = Color(0xFF633F00),
    onSecondaryContainer = SaffronContainer,
    tertiary = SaffronLight,
    background = Night,
    onBackground = NightText,
    surface = Night,
    onSurface = NightText,
    surfaceVariant = Moss,
    onSurfaceVariant = Lichen,
    outline = Color(0xFF8E9488),
    outlineVariant = Moss,
    surfaceContainerLowest = Color(0xFF0D100B),
    surfaceContainerLow = Color(0xFF1A1D18),
    surfaceContainer = Color(0xFF1E211C),
    surfaceContainerHigh = Color(0xFF282B26),
    surfaceContainerHighest = Color(0xFF333631),
)

@Composable
fun RecipeAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
