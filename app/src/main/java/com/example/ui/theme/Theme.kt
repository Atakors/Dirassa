package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LightEmeraldText,
    secondary = DarkOrangeAccent,
    tertiary = OffwhiteText,
    background = MidnightCanvas,
    surface = DarkGreySurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = OffwhiteText,
    onSurface = OffwhiteText
)

private val LightColorScheme = lightColorScheme(
    primary = AlgerianEmerald,
    secondary = GoldOrange,
    tertiary = CoolTextDark,
    background = SandIvory,
    surface = CalmCardSurface,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = CoolTextDark,
    onSurface = CoolTextDark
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
