package com.fpculcasi.carezze.ui.trend

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.fpculcasi.carezze.ui.components.charts.Sparkline
import com.fpculcasi.carezze.ui.theme.BrandColors
import com.fpculcasi.carezze.ui.theme.BrandShapes
import com.fpculcasi.carezze.ui.theme.BrandType
import com.fpculcasi.carezze.ui.theme.CarezzeTheme
import com.fpculcasi.carezze.ui.theme.LocalDarkTheme

/** Tile Andamento di una Persona per la Dashboard: tap su un tile apre «Andamento» su quella metrica. */
@Composable
fun PersonTrendTiles(
    personId: String,
    onOpenTrend: (TrendMetric) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TrendTilesViewModel = hiltViewModel(),
) {
    val flow = remember(personId) { viewModel.tilesFor(personId) }
    val tiles by flow.collectAsState()
    TrendTilesGrid(tiles, onOpenTrend, modifier)
}

@Composable
internal fun TrendTilesGrid(
    tiles: List<TrendTile>,
    onOpenTrend: (TrendMetric) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tiles.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { tile -> TrendTileCard(tile, { onOpenTrend(tile.metric) }, Modifier.weight(1f)) }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TrendTileCard(
    tile: TrendTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(BrandShapes.Tile)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClickLabel = "Apri andamento ${tile.metric.label}", onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(26.dp).clip(CircleShape).background(skyContainer()),
                contentAlignment = Alignment.Center,
            ) {
                Text(tile.metric.emoji(), fontSize = 13.sp)
            }
            Text(
                tile.metric.label.uppercase(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = BrandType.KindLabel.copy(fontSize = 11.sp, letterSpacing = 0.8.sp),
            )
        }
        Row(
            Modifier.padding(top = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                tile.headline,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(tile.unit, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(tile.detail, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = toneColor(tile.tone))
        Sparkline(tile.spark, BrandColors.Sky, Modifier.padding(top = 6.dp), bars = tile.bars)
    }
}

@Composable
private fun skyContainer(): Color =
    if (LocalDarkTheme.current) BrandColors.SkyContainerDark else BrandColors.SkyContainerLight

@Composable
private fun toneColor(tone: TileTone): Color {
    val dark = LocalDarkTheme.current
    return when (tone) {
        TileTone.POSITIVE -> if (dark) Color(0xFF6FD9A8) else Color(0xFF1B8F63)
        TileTone.NEGATIVE -> if (dark) Color(0xFFFF8A8A) else Color(0xFFD93E4C)
        TileTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

private fun TrendMetric.emoji(): String =
    when (this) {
        TrendMetric.WEIGHT -> "⚖️"
        TrendMetric.TEMPERATURE -> "🌡️"
        TrendMetric.DIAPER -> "🧷"
        TrendMetric.MEAL -> "🍼"
        TrendMetric.SLEEP -> "😴"
        TrendMetric.THERAPY -> "💊"
    }

@PreviewLightDark
@Composable
@Suppress("UnusedPrivateMember")
private fun TrendTilesPreview() {
    CarezzeTheme {
        TrendTilesGrid(
            tiles =
                listOf(
                    TrendTile(
                        TrendMetric.WEIGHT,
                        "6,8",
                        "kg",
                        "▲ +0,6 kg · 30 g",
                        TileTone.POSITIVE,
                        listOf(6.2, 6.3, 6.5, 6.8),
                        false,
                    ),
                    TrendTile(
                        TrendMetric.TEMPERATURE,
                        "36,8",
                        "°C",
                        "ok · max 38,6",
                        TileTone.NEUTRAL,
                        listOf(36.8, 37.8, 38.6, 36.8),
                        false,
                    ),
                    TrendTile(
                        TrendMetric.DIAPER,
                        "7",
                        "oggi",
                        "▼ −1 vs media",
                        TileTone.NEGATIVE,
                        listOf(8.0, 9.0, 7.0, 8.0, 7.0),
                        true,
                    ),
                    TrendTile(
                        TrendMetric.SLEEP,
                        "13h20",
                        "ieri",
                        "▲ +15 min",
                        TileTone.POSITIVE,
                        listOf(12.5, 13.0, 13.4),
                        false,
                    ),
                ),
            onOpenTrend = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
