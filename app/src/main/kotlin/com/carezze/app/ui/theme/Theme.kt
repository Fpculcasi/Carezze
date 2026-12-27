package com.fpculcasi.carezze.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Palette dal logo (5.7.1): navy/indigo/sky/violetto; dynamicColor volutamente disattivato (5.7.2).
private val DarkColorScheme =
    darkColorScheme(
        primary = BrandColors.Sky,
        onPrimary = BrandColors.OnSky,
        primaryContainer = BrandColors.SkyContainerDark,
        onPrimaryContainer = DarkOnPrimaryContainer,
        secondary = DarkSecondary,
        onSecondary = BrandColors.OnSky,
        secondaryContainer = BrandColors.TonalSurfaceDark,
        onSecondaryContainer = DarkOnSecondaryContainer,
        tertiary = DarkTertiary,
        onTertiary = DarkOnTertiary,
        tertiaryContainer = DarkTertiaryContainer,
        onTertiaryContainer = LightTertiaryContainer,
        background = DarkBackground,
        onBackground = DarkOnSurface,
        surface = DarkBackground,
        onSurface = DarkOnSurface,
        surfaceVariant = BrandColors.TonalSurfaceDark,
        onSurfaceVariant = BrandColors.OutlineMutedDark,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
        surfaceContainerLowest = DarkContainerLowest,
        surfaceContainerLow = DarkContainerLow,
        surfaceContainer = DarkContainer,
        surfaceContainerHigh = DarkContainerHigh,
        surfaceContainerHighest = DarkContainerHighest,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = BrandColors.Navy,
        onPrimary = Color.White,
        primaryContainer = BrandColors.SkyContainerLight,
        onPrimaryContainer = BrandColors.Navy,
        secondary = BrandColors.Indigo,
        onSecondary = Color.White,
        secondaryContainer = LightSecondaryContainer,
        onSecondaryContainer = BrandColors.Navy,
        tertiary = Violet,
        onTertiary = Color.White,
        tertiaryContainer = LightTertiaryContainer,
        onTertiaryContainer = LightOnTertiaryContainer,
        background = LightBackground,
        onBackground = LightOnSurface,
        surface = LightBackground,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = BrandColors.OutlineMutedLight,
        outline = LightOutline,
        outlineVariant = LightOutlineVariant,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = LightContainerLow,
        surfaceContainer = LightContainer,
        surfaceContainerHigh = LightContainerHigh,
        surfaceContainerHighest = LightContainerHighest,
    )

/** Tema effettivo (chiaro/scuro) dell'app, già risolto dalla preferenza `ThemeMode`. */
val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun CarezzeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content,
        )
    }
}
