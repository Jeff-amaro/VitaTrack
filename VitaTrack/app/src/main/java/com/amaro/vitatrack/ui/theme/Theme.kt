package com.amaro.vitatrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = LightVitaColors.blue,
    onPrimary = LightVitaColors.onBlue,
    primaryContainer = LightVitaColors.blueSoft,
    onPrimaryContainer = LightVitaColors.blue,
    secondary = LightVitaColors.grana,
    onSecondary = LightVitaColors.onGrana,
    secondaryContainer = LightVitaColors.granaSoft,
    onSecondaryContainer = LightVitaColors.grana,
    tertiary = LightVitaColors.goldInk,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFDF3D1),
    onTertiaryContainer = LightVitaColors.textPrimary,
    background = LightVitaColors.background,
    onBackground = LightVitaColors.textPrimary,
    surface = LightVitaColors.card,
    onSurface = LightVitaColors.textPrimary,
    surfaceVariant = LightVitaColors.card,
    onSurfaceVariant = LightVitaColors.textSecondary,
    outline = LightVitaColors.textSecondary,
    outlineVariant = LightVitaColors.line,
    error = LightVitaColors.error,
    onError = LightVitaColors.onError,
    scrim = LightVitaColors.scrim
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkVitaColors.blue,
    onPrimary = DarkVitaColors.onBlue,
    primaryContainer = DarkVitaColors.blueSoft,
    onPrimaryContainer = DarkVitaColors.blue,
    secondary = DarkVitaColors.grana,
    onSecondary = DarkVitaColors.onGrana,
    secondaryContainer = DarkVitaColors.granaSoft,
    onSecondaryContainer = DarkVitaColors.grana,
    tertiary = DarkVitaColors.goldInk,
    onTertiary = DarkVitaColors.onGold,
    tertiaryContainer = Color(0xFF332B10),
    onTertiaryContainer = DarkVitaColors.textPrimary,
    background = DarkVitaColors.background,
    onBackground = DarkVitaColors.textPrimary,
    surface = DarkVitaColors.card,
    onSurface = DarkVitaColors.textPrimary,
    surfaceVariant = DarkVitaColors.card,
    onSurfaceVariant = DarkVitaColors.textSecondary,
    outline = DarkVitaColors.textSecondary,
    outlineVariant = DarkVitaColors.line,
    error = DarkVitaColors.error,
    onError = DarkVitaColors.onError,
    scrim = DarkVitaColors.scrim
)

val LocalVitaColors = staticCompositionLocalOf {
    LightVitaColors
}

object VitaTheme {

    val colors: VitaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalVitaColors.current
}

@Composable
fun VitaTrackTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val vitaColors = if (darkTheme) DarkVitaColors else LightVitaColors

    CompositionLocalProvider(
        LocalVitaColors provides vitaColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
