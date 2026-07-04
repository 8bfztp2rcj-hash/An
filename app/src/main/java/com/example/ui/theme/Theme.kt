package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GoldMedium,
    secondary = BlueLight,
    tertiary = GoldLight,
    background = DarkBg,
    surface = DarkCard,
    onPrimary = BlueDark,
    onSecondary = DarkTextPrimary,
    onTertiary = BlueDark,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = BlueMedium,
    secondary = GoldMedium,
    tertiary = BlueLight,
    background = LightBg,
    surface = LightCard,
    onPrimary = LightCard,
    onSecondary = BlueDark,
    onTertiary = LightCard,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    error = ErrorRed
)

@Composable
fun MyApplicationTheme(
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
