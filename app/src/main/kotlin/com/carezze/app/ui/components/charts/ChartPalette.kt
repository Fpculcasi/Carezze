package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.fpculcasi.carezze.ui.theme.BrandColors
import com.fpculcasi.carezze.ui.theme.BrandTheme
import com.fpculcasi.carezze.ui.theme.ChartColors
import com.fpculcasi.carezze.ui.theme.LocalDarkTheme

/** Colori dei grafici sopra il gradient Brand, per tema chiaro/scuro (stile B del mockup 5.7.9). */
@Immutable
@Suppress("LongParameterList")
class ChartPalette(
    val main: Color,
    val series1: Color,
    val series2: Color,
    val series3: Color,
    val grid: Color,
    val axis: Color,
    val tooltipBackground: Color,
    val tooltipText: Color,
    val ring: Color,
    val bandNormal: Color,
    val bandLowGrade: Color,
    val bandFever: Color,
    val doseTaken: Color,
    val doseSkipped: Color,
    val doseMissed: Color,
    val onDose: Color,
) {
    fun series(index: Int): Color =
        when (index) {
            0 -> series1
            1 -> series2
            2 -> series3
            else -> axis
        }
}

private val DarkPalette =
    ChartPalette(
        main = Color.White,
        series1 = ChartColors.Series1OnGradient,
        series2 = ChartColors.Series2OnGradient,
        series3 = ChartColors.Series3OnGradient,
        grid = Color(0x29FFFFFF),
        axis = Color(0xB8FFFFFF),
        tooltipBackground = Color.White,
        tooltipText = BrandColors.Navy,
        ring = Color(0xFF2A3A7A),
        bandNormal = Color(0x296FD9A8),
        bandLowGrade = Color(0x33FFC266),
        bandFever = Color(0x3DFF8A8A),
        doseTaken = Color(0xFF6FD9A8),
        doseSkipped = Color(0xFFFFC266),
        doseMissed = Color(0xFFFF8A8A),
        onDose = BrandColors.OnSky,
    )

private val LightPalette =
    ChartPalette(
        main = BrandColors.Navy,
        series1 = ChartColors.Series1OnLight,
        series2 = ChartColors.Series2OnLight,
        series3 = ChartColors.Series3OnLight,
        grid = Color(0x24141C4D),
        axis = Color(0xFF4A5688),
        tooltipBackground = BrandColors.Navy,
        tooltipText = Color.White,
        ring = Color(0xFFE4EEFB),
        bandNormal = Color(0x291B8F63),
        bandLowGrade = Color(0x38E0891A),
        bandFever = Color(0x33D93E4C),
        doseTaken = Color(0xFF1B8F63),
        doseSkipped = Color(0xFFE0891A),
        doseMissed = Color(0xFFD93E4C),
        onDose = Color.White,
    )

@Composable
fun rememberChartPalette(): ChartPalette = if (LocalDarkTheme.current) DarkPalette else LightPalette

/** Colore del testo secondario (assi, legende) sopra il gradient. */
@Composable
fun chartMutedText(): Color = BrandTheme.colors.onSurfaceMuted
