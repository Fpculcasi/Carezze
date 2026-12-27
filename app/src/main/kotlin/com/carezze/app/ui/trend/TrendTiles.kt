package com.fpculcasi.carezze.ui.trend

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.WeightUnit
import com.fpculcasi.carezze.domain.usecase.stats.ActivityStats
import com.fpculcasi.carezze.domain.usecase.stats.SeriesPoint
import com.fpculcasi.carezze.domain.usecase.stats.UnitConversions
import com.fpculcasi.carezze.ui.theme.ChartColors
import java.time.Instant
import java.time.ZoneId
import kotlin.math.roundToInt

private const val SPARK_POINTS = 12
private const val TREND_DAYS = 30L
private const val WEEK_DAYS = 7L
private const val NO_DATA = "Nessun dato"
private const val DASH = "—"
private const val UP = "▲"
private const val DOWN = "▼"

/** Tile compatti della Dashboard (5.7.14): ultimo valore, trend e sparkline per Peso, Temp., Pannolini, Sonno. */
object TrendTiles {
    fun build(
        logs: List<ActivityLog>,
        temperatureUnit: TemperatureUnit,
        now: Instant,
        zone: ZoneId,
    ): List<TrendTile> =
        listOf(
            weight(logs, now),
            temperature(logs, temperatureUnit, now),
            diapers(logs, now, zone),
            sleep(logs, now, zone),
        )

    private fun weight(
        logs: List<ActivityLog>,
        now: Instant,
    ): TrendTile {
        val series = ActivityStats.weightSeries(logs, WeightUnit.KG)
        val last = series.lastOrNull() ?: return noData(TrendMetric.WEIGHT, "kg")
        val recent = series.filter { !it.time.isBefore(now.minusSeconds(TREND_DAYS * SECONDS_PER_DAY)) }
        val delta = recent.size.takeIf { it >= 2 }?.let { recent.last().value - recent.first().value }
        return TrendTile(
            metric = TrendMetric.WEIGHT,
            headline = number(last.value, 1),
            unit = "kg",
            detail = delta?.let { "${arrow(it)} ${signed(it, 1)} kg · $TREND_DAYS g" } ?: "ultimo peso",
            tone = delta.toneUp(),
            spark = series.sparkValues(),
            bars = false,
        )
    }

    private fun temperature(
        logs: List<ActivityLog>,
        unit: TemperatureUnit,
        now: Instant,
    ): TrendTile {
        val symbol = if (unit == TemperatureUnit.C) "°C" else "°F"
        val series = ActivityStats.temperatureSeries(logs, TemperatureUnit.C)
        val last = series.lastOrNull() ?: return noData(TrendMetric.TEMPERATURE, symbol)
        val week = series.filter { !it.time.isBefore(now.minusSeconds(WEEK_DAYS * SECONDS_PER_DAY)) }
        val max = week.maxOfOrNull { it.value } ?: last.value

        fun show(celsius: Double) = UnitConversions.convertTemperature(celsius, TemperatureUnit.C, unit)
        val (state, tone) =
            when {
                last.value >= ChartColors.LOW_GRADE_MAX_C -> "febbre" to TileTone.NEGATIVE
                last.value >= ChartColors.NORMAL_MAX_C -> "febbricola" to TileTone.NEGATIVE
                else -> "ok" to TileTone.NEUTRAL
            }
        return TrendTile(
            metric = TrendMetric.TEMPERATURE,
            headline = number(show(last.value), 1),
            unit = symbol,
            detail = "$state · max ${number(show(max), 1)}",
            tone = tone,
            spark = series.map { show(it.value) }.takeLast(SPARK_POINTS),
            bars = false,
        )
    }

    private fun diapers(
        logs: List<ActivityLog>,
        now: Instant,
        zone: ZoneId,
    ): TrendTile {
        val today = now.atZone(zone).toLocalDate()
        val days = ActivityStats.diapersPerDay(logs, today.minusDays(WEEK_DAYS - 1), today, zone)
        val counts = days.map { it.wet + it.dirty + it.both }
        if (counts.all { it == 0 }) return noData(TrendMetric.DIAPER, "oggi")
        val previous = counts.dropLast(1)
        val diff = (counts.last() - previous.average()).roundToInt()
        return TrendTile(
            metric = TrendMetric.DIAPER,
            headline = counts.last().toString(),
            unit = "oggi",
            detail = if (diff == 0) "in media" else "${arrow(diff.toDouble())} ${signed(diff.toDouble(), 0)} vs media",
            tone = if (diff < 0) TileTone.NEGATIVE else TileTone.NEUTRAL,
            spark = counts.map { it.toDouble() },
            bars = true,
        )
    }

    private fun sleep(
        logs: List<ActivityLog>,
        now: Instant,
        zone: ZoneId,
    ): TrendTile {
        val today = now.atZone(zone).toLocalDate()
        val days = ActivityStats.sleepPerDay(logs, today.minusDays(WEEK_DAYS - 1), today, zone).dropLast(1)
        val yesterday = days.lastOrNull()
        if (yesterday == null || days.all { it.totalHours == 0.0 }) return noData(TrendMetric.SLEEP, "ieri")
        val before = days.dropLast(1).filter { it.totalHours > 0 }
        val delta =
            before.takeIf { it.isNotEmpty() }?.let {
                yesterday.totalHours -
                    it.map { d -> d.totalHours }.average()
            }
        return TrendTile(
            metric = TrendMetric.SLEEP,
            headline = durationText(yesterday.totalHours).replace(" ", ""),
            unit = "ieri",
            detail = delta?.let { "${arrow(it)} ${signedDuration(it)}" } ?: "ieri",
            tone = delta.toneUp(),
            spark = days.map { it.totalHours },
            bars = false,
        )
    }

    private fun noData(
        metric: TrendMetric,
        unit: String,
    ) = TrendTile(metric, DASH, unit, NO_DATA, TileTone.NEUTRAL, emptyList(), metric == TrendMetric.DIAPER)

    private fun arrow(delta: Double) = if (delta >= 0) UP else DOWN

    private fun Double?.toneUp(): TileTone =
        when {
            this == null -> TileTone.NEUTRAL
            this >= 0 -> TileTone.POSITIVE
            else -> TileTone.NEGATIVE
        }

    private fun List<SeriesPoint>.sparkValues(): List<Double> = map { it.value }.takeLast(SPARK_POINTS)

    private const val SECONDS_PER_DAY = 86_400L
}
