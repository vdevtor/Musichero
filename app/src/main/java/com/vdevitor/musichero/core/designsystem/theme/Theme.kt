package com.vdevitor.musichero.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SageGreen,
    onPrimary = PaperSurface,
    secondary = WarmAmber,
    onSecondary = PaperSurface,
    background = CreamBackground,
    onBackground = Ink,
    surface = PaperSurface,
    onSurface = Ink,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = Stone
)

private val DarkColors = darkColorScheme(
    primary = Mint,
    onPrimary = DarkBackground,
    secondary = SoftGold,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = DarkStone
)

@Composable
fun MusicHeroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MusicHeroTypography,
        content = content
    )
}
