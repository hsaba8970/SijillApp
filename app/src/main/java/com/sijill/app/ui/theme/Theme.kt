package com.sijill.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PrimaryGreen = Color(0xFF1B4D3E)
private val OnPrimary = Color(0xFFFFFFFF)
private val PrimaryContainer = Color(0xFFD0E8DF)
private val OnPrimaryContainer = Color(0xFF0A2E23)
private val SecondarySlate = Color(0xFF3E5663)
private val BackgroundLight = Color(0xFFF6F8F7)
private val SurfaceLight = Color(0xFFFFFFFF)
private val SurfaceVariant = Color(0xFFE9EFEC)
private val ErrorRed = Color(0xFFB3261E)

private val LightColors = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = SecondarySlate,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceVariant,
    error = ErrorRed
)

@Composable
fun SijillTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
