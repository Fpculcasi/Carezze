package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil

/** Una colonna del grafico a barre: [values] impilati nell'ordine delle serie. */
data class BarSlot(
    val label: String,
    val fullLabel: String,
    val values: List<Int>,
)

private const val Y_STEP = 4
private const val MAX_LABELS = 7

/** Barre impilate per giorno con selezione/tooltip; la legenda è un [ChartLegend] separato. */
@Composable
fun StackedBarChart(
    slots: List<BarSlot>,
    seriesNames: List<String>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    height: Dp = 150.dp,
) {
    if (slots.isEmpty()) return
    val palette = rememberChartPalette()
    val measurer = rememberTextMeasurer()
    val max =
        remember(
            slots,
        ) { (ceil(slots.maxOf { it.values.sum() } / Y_STEP.toDouble()).toInt() * Y_STEP).coerceAtLeast(Y_STEP) }
    var selected by remember(slots) { mutableIntStateOf(initialSelection(slots)) }
    val labelStep = ceil(slots.size / MAX_LABELS.toDouble()).toInt()

    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(slots) {
                val plot = BarPlot(size.width.toFloat(), size.height.toFloat(), density, slots.size)
                detectTapGestures { selected = plot.slotAt(it.x) }
            }.pointerInput(slots) {
                val plot = BarPlot(size.width.toFloat(), size.height.toFloat(), density, slots.size)
                detectHorizontalDragGestures { change, _ ->
                    selected = plot.slotAt(change.position.x)
                    change.consume()
                }
            },
    ) {
        val plot = BarPlot(size.width, size.height, density, slots.size)
        val axis = axisTextStyle(palette)
        for (i in 0..2) {
            val value = max * i / 2
            val y = plot.y(value, max)
            drawLine(palette.grid, Offset(plot.left, y), Offset(plot.right, y), strokeWidth = 1.dp.toPx())
            drawAxisText(measurer, value.toString(), axis, plot.left - 6.dp.toPx(), y, HAlign.END)
        }
        slots.forEachIndexed { index, slot ->
            val x = plot.barLeft(index)
            var acc = 0
            slot.values.forEachIndexed { series, value ->
                if (value <= 0) return@forEachIndexed
                val top = plot.y(acc + value, max)
                val bottom = plot.y(acc, max)
                drawRoundRect(
                    color = palette.series(series),
                    topLeft = Offset(x, top),
                    size = Size(plot.barWidth, (bottom - top - 1.dp.toPx()).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                )
                acc += value
            }
            if ((slots.lastIndex - index) % labelStep == 0) {
                drawAxisText(
                    measurer,
                    slot.label,
                    axis,
                    x + plot.barWidth / 2f,
                    plot.bottom + 12.dp.toPx(),
                    HAlign.CENTER,
                )
            }
        }
        val sel = slots[selected.coerceIn(0, slots.lastIndex)]
        val anchor = Offset(plot.barLeft(selected) + plot.barWidth / 2f, plot.y(sel.values.sum(), max))
        drawTooltip(measurer, tooltipText(sel, seriesNames), palette, anchor, plot.left, plot.right)
    }
}

private fun tooltipText(
    slot: BarSlot,
    names: List<String>,
): String {
    val parts = slot.values.mapIndexedNotNull { i, v -> if (v > 0) "$v ${names.getOrElse(i) { "" }}".trim() else null }
    return if (parts.isEmpty()) {
        "${slot.fullLabel} · nessun evento"
    } else {
        "${slot.fullLabel} · ${parts.joinToString(
            ", ",
        )}"
    }
}

private class BarPlot(
    width: Float,
    height: Float,
    density: Float,
    private val count: Int,
) {
    val left = 26f * density
    val right = width - 8f * density
    val top = 12f * density
    val bottom = height - 22f * density
    private val slotWidth = (right - left) / count
    val barWidth = slotWidth * 0.56f

    fun barLeft(index: Int): Float = left + slotWidth * index + (slotWidth - barWidth) / 2f

    fun y(
        value: Int,
        max: Int,
    ): Float = top + (1 - value / max.toFloat()) * (bottom - top)

    fun slotAt(touchX: Float): Int = ((touchX - left) / slotWidth).toInt().coerceIn(0, count - 1)
}

/** Voce di legenda: pallino colorato + testo. */
data class LegendItem(
    val label: String,
    val color: Color,
)

@Composable
fun ChartLegend(
    items: List<LegendItem>,
    modifier: Modifier = Modifier,
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        items.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(item.color))
                Text(item.label, color = chartMutedText(), fontSize = 11.sp)
            }
        }
    }
}

/** Legenda per le serie 0..n del [rememberChartPalette]. */
@Composable
fun seriesLegend(names: List<String>): List<LegendItem> {
    val palette = rememberChartPalette()
    return names.mapIndexed { i, name -> LegendItem(name, palette.series(i)) }
}

@Composable
fun StackedBarChartWithLegend(
    slots: List<BarSlot>,
    seriesNames: List<String>,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        StackedBarChart(slots, seriesNames, contentDescription)
        ChartLegend(seriesLegend(seriesNames))
    }
}

/** Selezione iniziale: l'ultimo giorno con eventi (altrimenti l'ultimo), così il tooltip non copre barre vuote. */
private fun initialSelection(slots: List<BarSlot>): Int =
    slots.indexOfLast { it.values.sum() > 0 }.takeIf { it >= 0 } ?: slots.lastIndex
