package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppExtraColors(
    val accentLink: Color,
    val disabledButton: Color,
    val disabledButtonText: Color,
    val fieldUnderline: Color,
    val softBadgeBackground: Color,
)

val LocalExtraColors = staticCompositionLocalOf {
    AppExtraColors(
        accentLink = EmeraldDeep,
        disabledButton = LightDisabledButton,
        disabledButtonText = LightDisabledText,
        fieldUnderline = EmeraldPrimary,
        softBadgeBackground = EmeraldLightTint,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightTint,
    onPrimaryContainer = EmeraldDeep,
    secondary = EmeraldDeep,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = ErrorRed,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldVibrant,
    onPrimary = DarkBackground,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = EmeraldLightTint,
    secondary = EmeraldPrimary,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = ErrorRed,
    onError = Color.White,
)

@Composable
fun TawasolTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) {
        AppExtraColors(
            accentLink = EmeraldVibrant,
            disabledButton = DarkDisabledButton,
            disabledButtonText = DarkDisabledText,
            fieldUnderline = EmeraldVibrant,
            softBadgeBackground = EmeraldDarkContainer,
        )
    } else {
        AppExtraColors(
            accentLink = EmeraldDeep,
            disabledButton = LightDisabledButton,
            disabledButtonText = LightDisabledText,
            fieldUnderline = EmeraldPrimary,
            softBadgeBackground = EmeraldLightTint,
        )
    }

    CompositionLocalProvider(LocalExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
