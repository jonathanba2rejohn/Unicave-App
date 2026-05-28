package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Cav_Primary,
    secondary = Cav_Secondary,
    tertiary = Cav_Tertiary,
    background = Cav_Background,
    surface = Cav_Surface,
    outline = Cav_Outline
)

@Composable
fun UNICAVETheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
