package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CrystalDarkColorScheme = darkColorScheme(
    primary = PrimaryBlue3D,
    secondary = SecondaryPurple3D,
    tertiary = EmeraldSuccess3D,
    background = GlassBackground,
    surface = DarkSurface3D,
    surfaceVariant = CardSurface3D,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = CrystalTextPrimary,
    onSurface = CrystalTextPrimary,
    onSurfaceVariant = CrystalTextSecondary,
    outline = CardBorder3D,
    error = RoseError3D
)

@Composable
fun BroadcastListTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CrystalDarkColorScheme,
        typography = Typography,
        content = content
    )
}
