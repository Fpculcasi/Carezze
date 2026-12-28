package com.fpculcasi.carezze.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design tokens "Brand Gradient" (mockup: `.bemyagent/work/8/8.7/mockups/index.html`, stile B).
 * I colori "sopra il gradient" dipendono dal tema: vedi [BrandSurfaceColors].
 * I gradient dei widget sono duplicati in `res/drawable{,-night}/widget_bg_brand.xml`: tenere i valori allineati.
 */
object BrandColors {
    val Navy = Color(0xFF141C4D)
    val Indigo = Color(0xFF324788)
    val Sky = Color(0xFF3AAEE7)
    val OnSky = Color(0xFF0B1030)

    /** Superfici tonal e selezione (fuori dal gradient). */
    val SkyContainerLight = Color(0xFFDDF1FB)
    val SkyContainerDark = Color(0xFF1F3B52)
    val TonalSurfaceLight = Color(0xFFEEF1FA)
    val TonalSurfaceDark = Color(0xFF2A2F55)
    val OutlineMutedLight = Color(0xFF5B6491)
    val OutlineMutedDark = Color(0xFFA9B0D6)

    /** Colori di gradient/testo/chip per le superfici gradient, nella variante chiara o scura. */
    fun surface(dark: Boolean): BrandSurfaceColors = if (dark) DarkSurface else LightSurface

    private val DarkSurface =
        BrandSurfaceColors(
            gradientStart = Color(0xFF0A0E2C),
            gradientEnd = Color(0xFF1F2D66),
            onSurface = Color.White,
            onSurfaceMuted = Color(0xBFFFFFFF),
            kind = Sky,
            glass = Color(0x21FFFFFF),
            chipBackground = Color(0x403AAEE7),
            chipText = Color(0xFFBFE6FA),
            warningBackground = Color(0x40FF8A80),
            warningText = Color(0xFFFFB4AC),
        )

    private val LightSurface =
        BrandSurfaceColors(
            gradientStart = Color(0xFFEAF5FD),
            gradientEnd = Color(0xFFC9DAF6),
            onSurface = Navy,
            onSurfaceMuted = Color(0xFF4A5688),
            kind = Color(0xFF1A6FA5),
            glass = Color(0xB3FFFFFF),
            chipBackground = Color(0x333AAEE7),
            chipText = Color(0xFF0B4F7A),
            warningBackground = Color(0x33E5534B),
            warningText = Color(0xFFA3261F),
        )
}

/** Colori sopra una superficie gradient (card Persona, header, Welcome, widget). */
@Immutable
@Suppress("LongParameterList")
class BrandSurfaceColors(
    val gradientStart: Color,
    val gradientEnd: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val kind: Color,
    val glass: Color,
    val chipBackground: Color,
    val chipText: Color,
    val warningBackground: Color,
    val warningText: Color,
)

/** Accesso tematico ai colori Brand: `BrandTheme.colors.onSurface` segue [LocalDarkTheme]. */
object BrandTheme {
    val colors: BrandSurfaceColors
        @Composable get() = BrandColors.surface(LocalDarkTheme.current)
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

fun brandGradient(dark: Boolean): Brush {
    val colors = BrandColors.surface(dark)
    return Brush.linearGradient(
        colors = listOf(colors.gradientStart, colors.gradientEnd),
        start = Offset.Zero,
        end = Offset.Infinite,
    )
}

@Composable
fun rememberBrandGradient(): Brush = brandGradient(LocalDarkTheme.current)

/** Colori serie grafici (5.7.10); varianti "OnGradient" più chiare per lo stile B (sfondo gradient scuro). */
object ChartColors {
    val Series1 = Color(0xFF3AAEE7)
    val Series2 = Color(0xFFF2A33A)
    val Series3 = Color(0xFFA456E0)
    val Series1OnGradient = Color(0xFF5CC3F2)
    val Series2OnGradient = Color(0xFFFFC266)
    val Series3OnGradient = Color(0xFFC58BF2)

    /** Varianti più scure per il gradient chiaro (tema chiaro). */
    val Series1OnLight = Color(0xFF1E8FD0)
    val Series2OnLight = Color(0xFFE0891A)
    val Series3OnLight = Color(0xFF8E3FCF)

    /** Bande temperatura (°C): normale, febbricola, febbre. */
    const val NORMAL_MAX_C = 37.5
    const val LOW_GRADE_MAX_C = 38.0
    const val FEVER_MAX_C = 39.0
    const val NORMAL_MIN_C = 36.1
}
