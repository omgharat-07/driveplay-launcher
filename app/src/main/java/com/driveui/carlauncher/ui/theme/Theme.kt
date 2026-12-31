package com.driveui.carlauncher.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.driveui.carlauncher.model.WallpaperPreset

object CarColors {
    val DockGlass = Color(0xDC0F131B)
    val CardGlass = Color(0xBA171D28)
    val CardGlassElevated = Color(0xDE1E2534)
    val ModalSurface = Color(0xF5141923)
    val GlassBorder = Color(0x2FFFFFFF)
    val SubtleDivider = Color(0x1EFFFFFF)
    val AccentBlue = Color(0xFF3A9BFF)
    val AccentGreen = Color(0xFF32D74B)
    val AccentAmber = Color(0xFFFFB340)
    val DangerRed = Color(0xFFFF5A5F)
    val TextPrimary = Color(0xFFF7F9FC)
    val TextSecondary = Color(0xB8DCE3EE)
    val TextMuted = Color(0x78A8B3C5)
}

private val DrivePlayDarkScheme = darkColorScheme(
    primary = CarColors.AccentBlue,
    onPrimary = Color.White,
    secondary = CarColors.AccentGreen,
    surface = CarColors.ModalSurface,
    onSurface = CarColors.TextPrimary,
    background = Color(0xFF090C12),
    onBackground = CarColors.TextPrimary,
    error = CarColors.DangerRed
)

@Composable
fun DrivePlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DrivePlayDarkScheme,
        content = content
    )
}

@Composable
fun CarWallpaperBackground(
    preset: WallpaperPreset,
    modifier: Modifier = Modifier
) {
    val palette = wallpaperPalette(preset)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(palette.baseTop, palette.baseMid, palette.baseBottom),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowPrimary.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w * 0.24f, h * 0.18f),
                radius = maxOf(w, h) * 0.62f
            ),
            center = Offset(w * 0.24f, h * 0.18f),
            radius = maxOf(w, h) * 0.62f
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowSecondary.copy(alpha = 0.48f), Color.Transparent),
                center = Offset(w * 0.82f, h * 0.78f),
                radius = maxOf(w, h) * 0.58f
            ),
            center = Offset(w * 0.82f, h * 0.78f),
            radius = maxOf(w, h) * 0.58f
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowAccent.copy(alpha = 0.30f), Color.Transparent),
                center = Offset(w * 0.64f, h * 0.15f),
                radius = maxOf(w, h) * 0.42f
            ),
            center = Offset(w * 0.64f, h * 0.15f),
            radius = maxOf(w, h) * 0.42f
        )
    }
}

data class WallpaperPalette(
    val baseTop: Color,
    val baseMid: Color,
    val baseBottom: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val glowAccent: Color
)

fun wallpaperPalette(preset: WallpaperPreset): WallpaperPalette = when (preset) {
    WallpaperPreset.MIDNIGHT_AURORA -> WallpaperPalette(
        baseTop = Color(0xFF0A101E),
        baseMid = Color(0xFF101F38),
        baseBottom = Color(0xFF090D16),
        glowPrimary = Color(0xFF2072FF),
        glowSecondary = Color(0xFF12B89A),
        glowAccent = Color(0xFF7B4DFF)
    )
    WallpaperPreset.CARPLAY_BLUE -> WallpaperPalette(
        baseTop = Color(0xFF091830),
        baseMid = Color(0xFF0F3566),
        baseBottom = Color(0xFF081224),
        glowPrimary = Color(0xFF2B95FF),
        glowSecondary = Color(0xFF00C2FF),
        glowAccent = Color(0xFF4D6BFF)
    )
    WallpaperPreset.SUNSET_DRIVE -> WallpaperPalette(
        baseTop = Color(0xFF190E1C),
        baseMid = Color(0xFF33182B),
        baseBottom = Color(0xFF0E0B14),
        glowPrimary = Color(0xFFFF6B4A),
        glowSecondary = Color(0xFFB33978),
        glowAccent = Color(0xFFFFB247)
    )
    WallpaperPreset.EMERALD_DASH -> WallpaperPalette(
        baseTop = Color(0xFF081715),
        baseMid = Color(0xFF0E2C27),
        baseBottom = Color(0xFF060E0D),
        glowPrimary = Color(0xFF1EC88B),
        glowSecondary = Color(0xFF1589B3),
        glowAccent = Color(0xFF56E39F)
    )
    WallpaperPreset.CARBON_STEALTH -> WallpaperPalette(
        baseTop = Color(0xFF0C0E12),
        baseMid = Color(0xFF171B22),
        baseBottom = Color(0xFF08090C),
        glowPrimary = Color(0xFF3A4459),
        glowSecondary = Color(0xFF243042),
        glowAccent = Color(0xFF4C8DFF)
    )
}
