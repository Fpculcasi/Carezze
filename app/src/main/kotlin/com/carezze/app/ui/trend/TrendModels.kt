package com.fpculcasi.carezze.ui.trend

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.MedicationLog
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.usecase.stats.ChartPeriod
import com.fpculcasi.carezze.ui.components.charts.BarSlot
import com.fpculcasi.carezze.ui.components.charts.ChartBand
import com.fpculcasi.carezze.ui.components.charts.ChartPoint
import com.fpculcasi.carezze.ui.components.charts.DoseDot
import com.fpculcasi.carezze.ui.components.charts.TimelineRow

/** Metriche della schermata «Andamento» (tab) con i periodi selezionabili per ciascuna. */
enum class TrendMetric(
    val label: String,
    val periods: List<ChartPeriod>,
    val defaultPeriod: ChartPeriod,
) {
    WEIGHT(
        "Peso",
        listOf(ChartPeriod.MONTH, ChartPeriod.QUARTER, ChartPeriod.HALF_YEAR, ChartPeriod.ALL),
        ChartPeriod.QUARTER,
    ),
    TEMPERATURE("Temp.", listOf(ChartPeriod.WEEK, ChartPeriod.MONTH, ChartPeriod.ALL), ChartPeriod.WEEK),
    DIAPER("Pannolini", listOf(ChartPeriod.WEEK, ChartPeriod.MONTH, ChartPeriod.ALL), ChartPeriod.WEEK),
    MEAL("Pasti", listOf(ChartPeriod.WEEK, ChartPeriod.MONTH, ChartPeriod.ALL), ChartPeriod.WEEK),
    SLEEP("Sonno", listOf(ChartPeriod.WEEK, ChartPeriod.MONTH, ChartPeriod.ALL), ChartPeriod.WEEK),
    THERAPY("Terapia", listOf(ChartPeriod.WEEK, ChartPeriod.MONTH, ChartPeriod.ALL), ChartPeriod.MONTH),
    ;

    companion object {
        fun parse(value: String?): TrendMetric? = entries.firstOrNull { it.name == value }
    }
}

fun ChartPeriod.shortLabel(): String = days?.let { "$it g" } ?: "Tutto"

/** Dose terapia con i nomi per la lista letture. */
data class DoseEntry(
    val log: MedicationLog,
    val therapyName: String,
    val medicationName: String,
)

/** Dati grezzi della Persona per costruire un [TrendContent]. */
data class TrendInput(
    val personName: String,
    val logs: List<ActivityLog>,
    val doses: List<DoseEntry>,
    val temperatureUnit: TemperatureUnit,
)

data class TrendStat(
    val label: String,
    val value: String,
)

data class TrendRow(
    val title: String,
    val subtitle: String,
)

sealed interface TrendChart {
    /** [yTicks] = numero di intervalli sull'asse Y; [yDecimals] = decimali delle etichette. */
    data class Line(
        val points: List<ChartPoint>,
        val yMin: Double?,
        val yMax: Double?,
        val yTicks: Int,
        val yDecimals: Int,
        val bands: List<ChartBand>,
        val description: String,
    ) : TrendChart

    data class Bars(
        val slots: List<BarSlot>,
        val seriesNames: List<String>,
        val description: String,
    ) : TrendChart

    data class Sleep(
        val rows: List<TimelineRow>,
        val description: String,
    ) : TrendChart

    data class Doses(
        val doses: List<DoseDot>,
        val description: String,
    ) : TrendChart
}

/** Contenuto di una tab; [chart] null = nessun dato nel periodo. */
data class TrendContent(
    val kind: String,
    val headline: String,
    val unit: String?,
    val chip: String?,
    val chart: TrendChart?,
    val stats: List<TrendStat>,
    val rows: List<TrendRow>,
    val emptyMessage: String,
)

enum class TileTone { POSITIVE, NEGATIVE, NEUTRAL }

/** Tile compatto della Dashboard (5.7.14). */
data class TrendTile(
    val metric: TrendMetric,
    val headline: String,
    val unit: String,
    val detail: String,
    val tone: TileTone,
    val spark: List<Double>,
    val bars: Boolean,
)
