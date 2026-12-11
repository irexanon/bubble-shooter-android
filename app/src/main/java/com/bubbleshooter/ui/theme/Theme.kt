package com.bubbleshooter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BubbleShooterColorScheme = darkColorScheme(
    primary = GoldMid,
    onPrimary = Color(0xFF2B1300),
    primaryContainer = ShieldPurpleMid,
    onPrimaryContainer = Color.White,
    secondary = CrystalCyanMid,
    onSecondary = Color(0xFF001C38),
    secondaryContainer = CosmicSkyMid,
    onSecondaryContainer = Color.White,
    tertiary = CoralButtonMid,
    onTertiary = Color.White,
    background = CosmicSkyTop,
    onBackground = Color.White,
    surface = CosmicSkyMid,
    onSurface = Color.White,
    surfaceVariant = TileLockedFill,
    onSurfaceVariant = TileSilverMid
)

@Composable
fun BubbleShooterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BubbleShooterColorScheme,
        typography = Typography,
        content = content
    )
}
