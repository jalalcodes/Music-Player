package com.jllapps.mymusicplayer

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val DeepBlack = Color(0xFF09090B)
val CharcoalSurface = Color(0xFF131318)
val ElevatedCard = Color(0xFF1C1C24)
val ElectricPurple = Color(0xFFA855F7)
val SoftPurpleGlow = Color(0x33A855F7)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

val AmbientHeaderBrush = Brush.verticalGradient(
    colors = listOf(SoftPurpleGlow, DeepBlack)
)

val NowPlayingAmbientBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFF3B185F), Color(0xFF14111D), DeepBlack)
)

private val JlLDarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    background = DeepBlack,
    surface = CharcoalSurface,
    surfaceVariant = ElevatedCard,
    onPrimary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun JlLMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JlLDarkColorScheme,
        content = content
    )
}