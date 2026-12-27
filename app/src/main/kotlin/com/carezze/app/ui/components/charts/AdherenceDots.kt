package com.fpculcasi.carezze.ui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class DoseState { TAKEN, SKIPPED, MISSED, UPCOMING }

/** Una dose: [description] è letta da TalkBack (es. "26/12 08:00, presa"). */
data class DoseDot(
    val state: DoseState,
    val description: String,
)

private const val COLUMNS = 7

/** Griglia di pallini: presa ✓, saltata –, non registrata !, prevista tratteggiata. */
@Composable
fun AdherenceDots(
    doses: List<DoseDot>,
    labels: Triple<String, String, String>,
    modifier: Modifier = Modifier,
) {
    val palette = rememberChartPalette()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        doses.chunked(COLUMNS).forEach { rowDoses ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowDoses.forEach { dose ->
                    val color =
                        when (dose.state) {
                            DoseState.TAKEN -> palette.doseTaken
                            DoseState.SKIPPED -> palette.doseSkipped
                            DoseState.MISSED -> palette.doseMissed
                            DoseState.UPCOMING -> Color.Transparent
                        }
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(color)
                            .then(
                                if (dose.state ==
                                    DoseState.UPCOMING
                                ) {
                                    Modifier.border(2.dp, palette.grid, CircleShape)
                                } else {
                                    Modifier
                                },
                            ).semantics { contentDescription = dose.description },
                        contentAlignment = Alignment.Center,
                    ) {
                        val glyph =
                            when (dose.state) {
                                DoseState.TAKEN -> "✓"
                                DoseState.SKIPPED -> "–"
                                DoseState.MISSED -> "!"
                                DoseState.UPCOMING -> ""
                            }
                        Text(glyph, color = palette.onDose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                repeat(COLUMNS - rowDoses.size) { Box(Modifier.weight(1f)) }
            }
        }
        ChartLegend(
            listOf(
                LegendItem(labels.first, palette.doseTaken),
                LegendItem(labels.second, palette.doseSkipped),
                LegendItem(labels.third, palette.doseMissed),
            ),
        )
    }
}
