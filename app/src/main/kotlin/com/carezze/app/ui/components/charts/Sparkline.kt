package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Mini grafico senza assi per i tile della Dashboard: linea oppure barre (decorativo, nessun contentDescription). */
@Composable
fun Sparkline(
    values: List<Double>,
    color: Color,
    modifier: Modifier = Modifier,
    bars: Boolean = false,
) {
    Canvas(modifier.fillMaxWidth().height(36.dp)) {
        if (values.isEmpty()) return@Canvas
        val min = values.min()
        val range = (values.max() - min).let { if (it <= 0.0) 1.0 else it }
        val pad = 4.dp.toPx()
        val max = values.max().coerceAtLeast(1.0)

        fun y(v: Double) = size.height - pad - ((v - min) / range).toFloat() * (size.height - 2 * pad)
        if (bars) {
            val slot = size.width / values.size
            values.forEachIndexed { i, v ->
                val top = size.height - (v / max).toFloat() * (size.height - pad)
                drawRoundRect(
                    color,
                    Offset(i * slot + slot * 0.2f, top),
                    Size(slot * 0.6f, size.height - top),
                    CornerRadius(2.dp.toPx()),
                )
            }
        } else if (values.size == 1) {
            drawCircle(color, 3.dp.toPx(), Offset(size.width / 2f, y(values[0])))
        } else {
            val path = Path()
            values.forEachIndexed { i, v ->
                val x = i / (values.size - 1f) * size.width
                if (i == 0) path.moveTo(x, y(v)) else path.lineTo(x, y(v))
            }
            drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
