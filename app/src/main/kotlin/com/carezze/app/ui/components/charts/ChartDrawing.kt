@file:Suppress("MatchingDeclarationName")

package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class HAlign { START, CENTER, END }

internal fun axisTextStyle(
    palette: ChartPalette,
    sizeSp: Float = 10f,
) = TextStyle(color = palette.axis, fontSize = sizeSp.sp)

/** Disegna [text] con il centro verticale in [centerY] e l'allineamento orizzontale rispetto a [x]. */
internal fun DrawScope.drawAxisText(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    x: Float,
    centerY: Float,
    align: HAlign,
) {
    if (text.isEmpty()) return
    val layout = measurer.measure(text, style, maxLines = 1, softWrap = false)
    val left =
        when (align) {
            HAlign.START -> x
            HAlign.CENTER -> x - layout.size.width / 2f
            HAlign.END -> x - layout.size.width
        }
    drawText(layout, topLeft = Offset(left, centerY - layout.size.height / 2f))
}

/** Tooltip a pillola sopra [anchor] (sotto se non c'è spazio), contenuto entro [minX]..[maxX]. */
internal fun DrawScope.drawTooltip(
    measurer: TextMeasurer,
    text: String,
    palette: ChartPalette,
    anchor: Offset,
    minX: Float,
    maxX: Float,
) {
    val style = TextStyle(color = palette.tooltipText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    val layout = measurer.measure(text, style, maxLines = 1, softWrap = false)
    val padX = 8.dp.toPx()
    val padY = 4.dp.toPx()
    val width = layout.size.width + 2 * padX
    val height = layout.size.height + 2 * padY
    val gap = 10.dp.toPx()
    val left = (anchor.x - width / 2f).coerceIn(minX, maxOf(minX, maxX - width))
    val top = (anchor.y - gap - height).let { if (it < 0f) anchor.y + gap else it }
    drawRoundRect(
        color = palette.tooltipBackground,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(8.dp.toPx()),
    )
    drawText(layout, topLeft = Offset(left + padX, top + padY))
}
