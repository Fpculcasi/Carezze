package com.fpculcasi.carezze.ui.trend

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.fpculcasi.carezze.R
import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.WeightUnit
import com.fpculcasi.carezze.domain.usecase.stats.ChartPeriod
import com.fpculcasi.carezze.ui.components.charts.AdherenceDots
import com.fpculcasi.carezze.ui.components.charts.ChartCard
import com.fpculcasi.carezze.ui.components.charts.LineChart
import com.fpculcasi.carezze.ui.components.charts.PeriodSelector
import com.fpculcasi.carezze.ui.components.charts.SleepTimeline
import com.fpculcasi.carezze.ui.components.charts.StackedBarChartWithLegend
import com.fpculcasi.carezze.ui.theme.BrandColors
import com.fpculcasi.carezze.ui.theme.BrandShapes
import com.fpculcasi.carezze.ui.theme.BrandTheme
import com.fpculcasi.carezze.ui.theme.CarezzeTheme
import com.fpculcasi.carezze.ui.theme.LocalDarkTheme
import java.time.Instant
import java.time.ZoneId

@Composable
fun TrendScreen(
    onNavigateBack: () -> Unit,
    viewModel: TrendViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    TrendContentView(
        state = state,
        onNavigateBack = onNavigateBack,
        onSelectMetric = viewModel::selectMetric,
        onSelectPeriod = viewModel::selectPeriod,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TrendContentView(
    state: TrendUiState?,
    onNavigateBack: () -> Unit,
    onSelectMetric: (TrendMetric) -> Unit,
    onSelectPeriod: (ChartPeriod) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Andamento") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(painterResource(R.drawable.baseline_arrow_back_24), contentDescription = "Indietro")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            MetricTabs(selected = state?.metric, onSelect = onSelectMetric)
            val content = state?.content
            if (state != null && content != null) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        ChartCard(
                            kind = content.kind,
                            headline = content.headline,
                            unit = content.unit,
                            chip = content.chip,
                            trailing = {
                                PeriodSelector(
                                    options = state.metric.periods.map { it.shortLabel() },
                                    selectedIndex = state.metric.periods.indexOf(state.period),
                                    onSelect = { onSelectPeriod(state.metric.periods[it]) },
                                )
                            },
                        ) {
                            if (content.chart !=
                                null
                            ) {
                                TrendChartView(content.chart)
                            } else {
                                EmptyMessage(content.emptyMessage)
                            }
                        }
                    }
                    if (content.stats.isNotEmpty()) item { StatsRow(content.stats) }
                    if (content.rows.isNotEmpty()) item { RecentRows(content.rows) }
                }
            }
        }
    }
}

@Composable
private fun MetricTabs(
    selected: TrendMetric?,
    onSelect: (TrendMetric) -> Unit,
) {
    val dark = LocalDarkTheme.current
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(TrendMetric.entries) { metric ->
            val isSelected = metric == selected
            val container =
                when {
                    isSelected && dark -> BrandColors.SkyContainerDark
                    isSelected -> BrandColors.SkyContainerLight
                    dark -> BrandColors.TonalSurfaceDark
                    else -> BrandColors.TonalSurfaceLight
                }
            Text(
                text = metric.label,
                modifier =
                    Modifier
                        .clip(BrandShapes.Pill)
                        .background(container)
                        .border(2.dp, if (isSelected) BrandColors.Sky else Color.Transparent, BrandShapes.Pill)
                        .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(metric) })
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TrendChartView(chart: TrendChart) {
    when (chart) {
        is TrendChart.Line -> {
            val zone = ZoneId.systemDefault()
            LineChart(
                points = chart.points,
                yLabel = { number(it, chart.yDecimals) },
                xLabel = { dateText(Instant.ofEpochMilli(it), zone) },
                contentDescription = chart.description,
                yMin = chart.yMin,
                yMax = chart.yMax,
                yTicks = chart.yTicks,
                bands = chart.bands,
            )
        }
        is TrendChart.Bars ->
            StackedBarChartWithLegend(chart.slots, chart.seriesNames, chart.description)
        is TrendChart.Sleep ->
            SleepTimeline(
                chart.rows,
                nightLabel = "Notte",
                napLabel = "Pisolini",
                contentDescription = chart.description,
            )
        is TrendChart.Doses ->
            AdherenceDots(chart.doses, Triple("Presa", "Saltata", "Non registrata"))
    }
}

@Composable
private fun EmptyMessage(message: String) {
    Text(
        message,
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        color = BrandTheme.colors.onSurfaceMuted,
        fontSize = 14.sp,
    )
}

@Composable
private fun StatsRow(stats: List<TrendStat>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        stats.forEach { stat ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(BrandShapes.Tile)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(12.dp),
            ) {
                Text(
                    stat.value,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(stat.label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RecentRows(rows: List<TrendRow>) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(BrandShapes.Tile)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            "Ultime letture",
            modifier = Modifier.padding(vertical = 6.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    row.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(row.subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@PreviewLightDark
@Composable
@Suppress("UnusedPrivateMember")
private fun TrendScreenPreview() {
    val now = Instant.parse("2026-12-26T12:00:00Z")
    val logs =
        (0..40).map { i ->
            ActivityLog.Weight(
                "w$i",
                "p",
                now.minusSeconds(i * 3L * 86_400),
                "u",
                7.0 - i * 0.05,
                WeightUnit.KG,
                null,
                null,
                null,
            )
        }
    val input = TrendInput("Vicky", logs, emptyList(), TemperatureUnit.C)
    val period = ChartPeriod.QUARTER
    CarezzeTheme {
        TrendContentView(
            state =
                TrendUiState(
                    TrendMetric.WEIGHT,
                    period,
                    TrendBuilder.build(TrendMetric.WEIGHT, period, input, now, ZoneId.of("UTC")),
                ),
            onNavigateBack = {},
            onSelectMetric = {},
            onSelectPeriod = {},
        )
    }
}
