package com.ummugulsum.aklimdayken.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ummugulsum.aklimdayken.data.AppThemeMode

// Material 3'ün hazır renk rollerine (primary, background...) bizim renklerimizi yerleştiriyoruz.
// Sadece AYDINLIK şemalar var: telefon karanlık modda olsa bile uygulama aydınlık kalır.

private val NeseliColors = lightColorScheme(
    primary = NeseliPink, onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E8), onPrimaryContainer = Color(0xFF5C1235),
    secondary = NeseliLilac, onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE4FF), onSecondaryContainer = Color(0xFF34206B),
    tertiary = NeseliPeach, onTertiary = Color(0xFF4A1A08),
    tertiaryContainer = Color(0xFFFFE3D8), onTertiaryContainer = Color(0xFF5A2410),
    background = NeseliBackground, onBackground = NeseliInk,
    surface = NeseliBackground, onSurface = NeseliInk,
    surfaceVariant = Color(0xFFF8E7EF), onSurfaceVariant = Color(0xFF6B5560),
    outline = Color(0xFFD9B8C7), outlineVariant = Color(0xFFF0DCE5),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF0F6),
    surfaceContainer = Color(0xFFFDEAF2),
    surfaceContainerHigh = Color(0xFFFBE4EE),
    surfaceContainerHighest = Color(0xFFF8DEEA)
)

private val SadeColors = lightColorScheme(
    primary = SadeNavy, onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE2EE), onPrimaryContainer = Color(0xFF16213A),
    secondary = SadeSage, onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EAE4), onSecondaryContainer = Color(0xFF27352B),
    tertiary = SadeTaupe, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF1E6DA), onTertiaryContainer = Color(0xFF4A3320),
    background = SadeIvory, onBackground = SadeInk,
    surface = SadeIvory, onSurface = SadeInk,
    surfaceVariant = Color(0xFFECE8E1), onSurfaceVariant = Color(0xFF5B5F66),
    outline = Color(0xFFC9C3B8), outlineVariant = Color(0xFFE2DDD4),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F1EB),
    surfaceContainer = Color(0xFFF0ECE5),
    surfaceContainerHigh = Color(0xFFEBE6DE),
    surfaceContainerHighest = Color(0xFFE6E0D7)
)

// Neşeli modda köşeler iyice yuvarlak, Sade modda daha keskin ve ciddi.
private val NeseliShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp)
)
private val SadeShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp)
)

/** Material 3'te olmayan ek renkler: "tamamlandı" yeşili, başlık degradesi ve emoji kullanımı. */
data class ExtraColors(
    val success: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val useEmoji: Boolean
)

private val NeseliExtra = ExtraColors(NeseliMint, Color(0xFFE0559A), NeseliLilac, useEmoji = true)
private val SadeExtra = ExtraColors(SadeOlive, SadeNavy, Color(0xFF4F6185), useEmoji = false)

/** Ekranlardan "LocalExtraColors.current" ile okunur. */
val LocalExtraColors = staticCompositionLocalOf { NeseliExtra }

@Composable
fun AklimdaykenTheme(
    mode: AppThemeMode = AppThemeMode.NESELI,
    content: @Composable () -> Unit
) {
    val colors = if (mode == AppThemeMode.NESELI) NeseliColors else SadeColors
    val shapes = if (mode == AppThemeMode.NESELI) NeseliShapes else SadeShapes
    val extra = if (mode == AppThemeMode.NESELI) NeseliExtra else SadeExtra

    CompositionLocalProvider(LocalExtraColors provides extra) {
        MaterialTheme(
            colorScheme = colors,
            shapes = shapes,
            typography = Typography, // Type.kt dosyasındaki yazı stilleri
            content = content
        )
    }
}
