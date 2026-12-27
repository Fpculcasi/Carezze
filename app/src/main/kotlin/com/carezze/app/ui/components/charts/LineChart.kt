package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/** Punto del grafico a linee: [time] in epoch millis, [label] = testo del tooltip. */
data class ChartPoint(
    val time: Long,
    val value: Double,
    val label: String,
)

enum class BandLevel { NORMAL, LOW_GRADE, FEVER }

/** Fascia colorata sull'asse Y (es. soglie febbre). */
data class ChartBand(
    val from: Double,
    val to: Double,
    val label: String,
    val level: BandLevel,
)

private val PlotLeft = 36.dp
private val PlotRight = 10.dp
private val PlotTop = 12.dp
private val PlotBottom = 22.dp
private const val X_LABELS = 4
private const val AREA_ALPHA = 0.35f
private const val RANGE_PAD = 0.15

/**
 * Grafico a linee con area, griglia, fasce opzionali e selezione con tooltip (tap o trascinamento).
 * Stile B del mockup 5.7.9: i colori seguono il tema tramite [rememberChartPalette].
 */
@Composable
fun LineChart(
    points: List<ChartPoint>,
    yLabel: (Double) -> String,
    xLabel: (Long) -> String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
    yMin: Double? = null,
    yMax: Double? = null,
    yTicks: Int = 4,
    bands: List<ChartBand> = emptyList(),
) {
    if (points.isEmpty()) return
    val palette = rememberChartPalette()
    val measurer = rememberTextMeasurer()
    val (lo, hi) = remember(points, yMin, yMax) { valueRange(points, yMin, yMax) }
    var selected by remember(points) { mutableIntStateOf(points.lastIndex) }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(points) {
                val scale = LineScale(points, size.width.toFloat(), size.height.toFloat(), density, lo, hi)
                detectTapGestures { selected = scale.nearest(it.x) }
            }.pointerInput(points) {
                val scale = LineScale(points, size.width.toFloat(), size.height.toFloat(), density, lo, hi)
                detectHorizontalDragGestures { change, _ ->
                    selected = scale.nearest(change.position.x)
                    change.consume()
                }
            },
    ) {
        val scale = LineScale(points, size.width, size.height, density, lo, hi)
        drawBands(bands, scale, palette, measurer)
        drawGrid(scale, palette, measurer, yTicks, yLabel, xLabel)
        drawSeries(points, scale, palette)
        drawSelection(points[selected.coerceIn(0, points.lastIndex)], scale, palette, measurer)
    }
}

private fun valueRange(
    points: List<ChartPoint>,
    yMin: Double?,
    yMax: Double?,
): Pair<Double, Double> {
    if (yMin != null && yMax != null) return yMin to yMax
    val min = points.minOf { it.value }
    val max = points.maxOf { it.value }
    val pad = (max - min).let { if (it <= 0.0) 1.0 else it } * RANGE_PAD
    return floor((min - pad) * 2) / 2 to ceil((max + pad) * 2) / 2
}

/** Mappa (tempo, valore) → pixel dentro l'area di tracciato. */
private class LineScale(
    private val points: List<ChartPoint>,
    width: Float,
    height: Float,
    density: Float,
    val lo: Double,
    val hi: Double,
) {
    val left = PlotLeft.value * density
    val right = width - PlotRight.value * density
    val top = PlotTop.value * density
    val bottom = height - PlotBottom.value * density
    private val t0 = points.first().time
    private val t1 = points.last().time

    fun x(time: Long): Float =
        if (t1 == t0) (left + right) / 2f else left + (time - t0).toFloat() / (t1 - t0) * (right - left)

    fun y(value: Double): Float = top + (1 - ((value - lo) / (hi - lo)).toFloat()) * (bottom - top)

    fun timeAt(fraction: Float): Long = t0 + ((t1 - t0) * fraction).toLong()

    fun nearest(touchX: Float): Int = points.indices.minBy { abs(x(points[it].time) - touchX) }

    val singlePoint: Boolean get() = t1 == t0
}

private fun DrawScope.drawBands(
    bands: List<ChartBand>,
    scale: LineScale,
    palette: ChartPalette,
    measurer: TextMeasurer,
) {
    bands.forEach { band ->
        val top = scale.y(band.to).coerceIn(scale.top, scale.bottom)
        val bottom = scale.y(band.from).coerceIn(scale.top, scale.bottom)
        if (bottom <= top) return@forEach
        val color =
            when (band.level) {
                BandLevel.NORMAL -> palette.bandNormal
                BandLevel.LOW_GRADE -> palette.bandLowGrade
                BandLevel.FEVER -> palette.bandFever
            }
        drawRect(color, Offset(scale.left, top), Size(scale.right - scale.left, bottom - top))
        drawAxisText(
            measurer,
            band.label,
            axisTextStyle(palette, 9f),
            scale.right - 4.dp.toPx(),
            top + 8.dp.toPx(),
            HAlign.END,
        )
    }
}

private fun DrawScope.drawGrid(
    scale: LineScale,
    palette: ChartPalette,
    measurer: TextMeasurer,
    yTicks: Int,
    yLabel: (Double) -> String,
    xLabel: (Long) -> String,
) {
    val style = axisTextStyle(palette)
    for (i in 0..yTicks) {
        val value = scale.lo + (scale.hi - scale.lo) * i / yTicks
        val y = scale.y(value)
        drawLine(palette.grid, Offset(scale.left, y), Offset(scale.right, y), strokeWidth = 1.dp.toPx())
        drawAxisText(measurer, yLabel(value), style, scale.left - 6.dp.toPx(), y, HAlign.END)
    }
    val labelY = scale.bottom + 12.dp.toPx()
    if (scale.singlePoint) {
        drawAxisText(measurer, xLabel(scale.timeAt(0f)), style, (scale.left + scale.right) / 2f, labelY, HAlign.CENTER)
        return
    }
    for (i in 0 until X_LABELS) {
        val fraction = i / (X_LABELS - 1f)
        val align =
            when (i) {
                0 -> HAlign.START
                X_LABELS - 1 -> HAlign.END
                else -> HAlign.CENTER
            }
        val x = scale.left + fraction * (scale.right - scale.left)
        drawAxisText(measurer, xLabel(scale.timeAt(fraction)), style, x, labelY, align)
    }
}

private fun DrawScope.drawSeries(
    points: List<ChartPoint>,
    scale: LineScale,
    palette: ChartPalette,
) {
    if (points.size < 2) return
    val line = Path()
    points.forEachIndexed { i, p ->
        val x = scale.x(p.time)
        val y = scale.y(p.value)
        if (i == 0) line.moveTo(x, y) else line.lineTo(x, y)
    }
    val area =
        Path().apply {
            addPath(line)
            lineTo(scale.x(points.last().time), scale.bottom)
            lineTo(scale.x(points.first().time), scale.bottom)
            close()
        }
    drawPath(
        area,
        Brush.verticalGradient(
            listOf(palette.main.copy(alpha = AREA_ALPHA), Color.Transparent),
            startY = scale.top,
            endY = scale.bottom,
        ),
    )
    drawPath(line, palette.main, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawSelection(
    point: ChartPoint,
    scale: LineScale,
    palette: ChartPalette,
    measurer: TextMeasurer,
) {
    val center = Offset(scale.x(point.time), scale.y(point.value))
    drawLine(
        palette.grid,
        Offset(center.x, scale.top),
        Offset(center.x, scale.bottom),
        strokeWidth = 1.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())),
    )
    drawCircle(palette.ring, 6.5.dp.toPx(), center)
    drawCircle(palette.main, 4.5.dp.toPx(), center)
    drawTooltip(measurer, point.label, palette, center, scale.left, scale.right)
}
