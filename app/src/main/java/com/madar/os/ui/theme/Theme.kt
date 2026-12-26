package com.madar.os.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Gold = Color(0xFFD4AF37)
private val DeepNavy = Color(0xFF0B1437)
private val RoyalBlue = Color(0xFF1E3A8A)
private val Cream = Color(0xFFFAF7F0)

private val LightColors = lightColorScheme(
    primary = RoyalBlue,
    secondary = Gold,
    background = Cream,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = DeepNavy,
    onSurface = DeepNavy
)

private val DarkColors = darkColorScheme(
    primary = Gold,
    secondary = Color(0xFFE8C766),
    background = DeepNavy,
    surface = Color(0xFF131D4A),
    onPrimary = DeepNavy,
    onBackground = Cream,
    onSurface = Cream
)

@Composable
fun MadarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
