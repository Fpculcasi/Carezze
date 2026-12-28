@file:Suppress("MatchingDeclarationName")

package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.fpculcasi.carezze.domain.usecase.stats.SleepSegment

/** Riga della timeline: un giorno con i suoi tratti di sonno; [label]/[total] vuoti = non disegnati. */
data class TimelineRow(
    val label: String,
    val segments: List<SleepSegment>,
    val total: String,
)

private val DENSE_ROW = 12.dp
private val NORMAL_ROW = 17.dp
private const val DENSE_FROM = 14
private val GRID_HOURS = listOf(0, 6, 12, 18, 24)

/** Timeline del sonno: una riga per giorno su asse 0–24 h, notte e pisolini in colori diversi. */
@Composable
fun SleepTimeline(
    rows: List<TimelineRow>,
    nightLabel: String,
    napLabel: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    if (rows.isEmpty()) return
    val palette = rememberChartPalette()
    val measurer = rememberTextMeasurer()
    val rowHeight = if (rows.size > DENSE_FROM) DENSE_ROW else NORMAL_ROW
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(rowHeight * rows.size + 24.dp)
                .semantics { this.contentDescription = contentDescription },
        ) {
            val axis = axisTextStyle(palette)
            val left = 40.dp.toPx()
            val right = size.width - 46.dp.toPx()
            val rowPx = rowHeight.toPx()
            val barHeight = rowPx - 5.dp.toPx()
            val gridBottom = rowPx * rows.size + 2.dp.toPx()

            fun x(hour: Double) = left + (hour / 24.0).toFloat() * (right - left)
            GRID_HOURS.forEach { hour ->
                drawLine(
                    palette.grid,
                    Offset(x(hour.toDouble()), 2.dp.toPx()),
                    Offset(x(hour.toDouble()), gridBottom),
                    1.dp.toPx(),
                )
                drawAxisText(
                    measurer,
                    hour.toString(),
                    axis,
                    x(hour.toDouble()),
                    gridBottom + 10.dp.toPx(),
                    HAlign.CENTER,
                )
            }
            rows.forEachIndexed { i, row ->
                val top = 4.dp.toPx() + i * rowPx
                drawAxisText(measurer, row.label, axis, left - 6.dp.toPx(), top + barHeight / 2f, HAlign.END)
                row.segments.forEach { segment ->
                    drawRoundRect(
                        color = if (segment.night) palette.series3 else palette.series1,
                        topLeft = Offset(x(segment.startHour), top),
                        size = Size(x(segment.endHour) - x(segment.startHour), barHeight),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )
                }
                drawAxisText(measurer, row.total, axis, right + 6.dp.toPx(), top + barHeight / 2f, HAlign.START)
            }
        }
        ChartLegend(listOf(LegendItem(nightLabel, palette.series3), LegendItem(napLabel, palette.series1)))
    }
}
