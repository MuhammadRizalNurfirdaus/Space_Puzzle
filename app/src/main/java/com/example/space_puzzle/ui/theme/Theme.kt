package com.example.space_puzzle.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SpaceColorScheme = darkColorScheme(
    primary = SpacePurple,
    onPrimary = SpaceWhite,
    primaryContainer = SpaceMedium,
    onPrimaryContainer = SpaceWhite,
    secondary = SpaceCyan,
    onSecondary = SpaceDeepDark,
    secondaryContainer = SpaceNebula,
    onSecondaryContainer = SpaceWhite,
    tertiary = SpaceGold,
    onTertiary = SpaceDeepDark,
    tertiaryContainer = SpaceNebula,
    onTertiaryContainer = SpaceWhite,
    error = SpaceRed,
    onError = SpaceWhite,
    errorContainer = SpaceRed,
    onErrorContainer = SpaceWhite,
    background = SpaceDeepDark,
    onBackground = SpaceWhite,
    surface = SpaceDark,
    onSurface = SpaceWhite,
    surfaceVariant = SpaceMedium,
    onSurfaceVariant = TextSecondary,
    outline = SpacePurple,
    outlineVariant = SpaceNebula,
    inverseSurface = SpaceWhite,
    inverseOnSurface = SpaceDeepDark,
    inversePrimary = SpacePurple
)

@Composable
fun Space_PuzzleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpaceColorScheme,
        typography = SpaceTypography,
        content = content
    )
}
