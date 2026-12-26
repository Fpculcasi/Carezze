package com.fpculcasi.carezze.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design tokens "Brand Gradient" (mockup: `.bemyagent/work/8/8.7/mockups/index.html`, stile B).
 * Il gradient del widget è duplicato in `res/drawable{,-night}/widget_bg_brand.xml`: tenere i valori allineati.
 */
object BrandColors {
    val Navy = Color(0xFF141C4D)
    val Indigo = Color(0xFF324788)
    val Sky = Color(0xFF3AAEE7)

    val GradientStartLight = Navy
    val GradientEndLight = Indigo
    val GradientStartDark = Color(0xFF0A0E2C)
    val GradientEndDark = Color(0xFF1F2D66)

    /** Testo/superfici sopra il gradient. */
    val OnGradient = Color.White
    val OnGradientMuted = Color(0xBFFFFFFF)
    val Glass = Color(0x21FFFFFF)
    val SkyOnGradient = Sky
    val SkyChipBackground = Color(0x403AAEE7)
    val SkyChipText = Color(0xFFBFE6FA)
    val CoralChipBackground = Color(0x40FF8A80)
    val CoralChipText = Color(0xFFFFB4AC)
    val OnSky = Color(0xFF0B1030)

    /** Superfici tonal e selezione (fuori dal gradient). */
    val SkyContainerLight = Color(0xFFDDF1FB)
    val SkyContainerDark = Color(0xFF1F3B52)
    val TonalSurfaceLight = Color(0xFFEEF1FA)
    val TonalSurfaceDark = Color(0xFF2A2F55)
    val OutlineMutedLight = Color(0xFF5B6491)
    val OutlineMutedDark = Color(0xFFA9B0D6)
}

object BrandShapes {
    val Card = RoundedCornerShape(28.dp)
    val Tile = RoundedCornerShape(20.dp)
    val SelectableCard = RoundedCornerShape(18.dp)
    val Pill = CircleShape
}

object BrandType {
    /** Etichetta di categoria in MAIUSCOLO (es. "TERAPIA"). */
    val KindLabel = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.3.sp)
    val Title = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold)
    val Headline = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
}

fun brandGradient(dark: Boolean): Brush =
    Brush.linearGradient(
        colors =
            if (dark) {
                listOf(BrandColors.GradientStartDark, BrandColors.GradientEndDark)
            } else {
                listOf(BrandColors.GradientStartLight, BrandColors.GradientEndLight)
            },
        start = Offset.Zero,
        end = Offset.Infinite,
    )

@Composable
fun rememberBrandGradient(): Brush = brandGradient(isSystemInDarkTheme())
