package com.fpculcasi.carezze.ui.trend

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.MealType
import com.fpculcasi.carezze.domain.model.MeasurementMethod
import com.fpculcasi.carezze.domain.model.MedicationStatus
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.WeightUnit
import com.fpculcasi.carezze.domain.usecase.stats.ActivityStats
import com.fpculcasi.carezze.domain.usecase.stats.ChartPeriod
import com.fpculcasi.carezze.domain.usecase.stats.SleepSegments
import com.fpculcasi.carezze.domain.usecase.stats.UnitConversions
import com.fpculcasi.carezze.domain.usecase.stats.sleepIntervals
import com.fpculcasi.carezze.ui.components.charts.BandLevel
import com.fpculcasi.carezze.ui.components.charts.BarSlot
import com.fpculcasi.carezze.ui.components.charts.ChartBand
import com.fpculcasi.carezze.ui.components.charts.ChartPoint
import com.fpculcasi.carezze.ui.components.charts.DoseDot
import com.fpculcasi.carezze.ui.components.charts.DoseState
import com.fpculcasi.carezze.ui.components.charts.TimelineRow
import com.fpculcasi.carezze.ui.theme.ChartColors
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.ceil
import kotlin.math.floor

private const val RECENT_ROWS = 5
private const val MAX_DOSE_DOTS = 28
private const val MONTH_LABEL_STEP = 5
private const val DAYS_PER_WEEK = 7

/** Oltre questi giorni le barre diventano settimanali; la timeline del sonno mostra solo gli ultimi. */
private const val WEEKLY_FROM_DAYS = 90
private const val MAX_TIMELINE_DAYS = 90
private const val FEVER_THRESHOLD_C = ChartColors.LOW_GRADE_MAX_C

/**
 * Costruisce il contenuto di una tab «Andamento» da dati grezzi (puro, testabile JVM, 5.7.13).
 * Il giorno è sempre calcolato in [zone]; [now] è iniettato.
 */
object TrendBuilder {
    fun build(
        metric: TrendMetric,
        period: ChartPeriod,
        input: TrendInput,
        now: Instant,
        zone: ZoneId,
    ): TrendContent {
        val context = BuildContext(input, period, now, zone)
        return when (metric) {
            TrendMetric.WEIGHT -> weight(context)
            TrendMetric.TEMPERATURE -> temperature(context)
            TrendMetric.DIAPER -> diapers(context)
            TrendMetric.MEAL -> meals(context)
            TrendMetric.SLEEP -> sleep(context)
            TrendMetric.THERAPY -> therapy(context)
        }
    }

    private fun weight(c: BuildContext): TrendContent {
        val kind = "Peso · ${c.input.personName}"
        val series = ActivityStats.weightSeries(c.input.logs, WeightUnit.KG).filter { c.inPeriod(it.time) }
        val summary = ActivityStats.summarize(series) ?: return empty(kind, "Nessun peso registrato nel periodo")
        val points =
            series.map {
                ChartPoint(it.time.toEpochMilli(), it.value, "${dateText(it.time, c.zone)} · ${number(it.value, 2)} kg")
            }
        val span = if (c.period == ChartPeriod.ALL) "da inizio" else c.period.shortLabel()
        return TrendContent(
            kind = kind,
            headline = number(summary.last, 1),
            unit = "kg",
            chip = "${signed(summary.delta, 1)} kg · $span",
            chart =
                TrendChart.Line(
                    points,
                    null,
                    null,
                    yTicks = 4,
                    yDecimals = 1,
                    bands = emptyList(),
                    description = "Grafico del peso: da ${number(summary.first, 1)} a ${number(summary.last, 1)} kg",
                ),
            stats =
                listOf(
                    TrendStat("Ultimo", "${number(summary.last, 1)} kg"),
                    TrendStat("Variazione", "${signed(summary.delta, 1)} kg"),
                    TrendStat("Media", "${number(summary.average, 1)} kg"),
                ),
            rows =
                c.input.logs
                    .filterIsInstance<ActivityLog.Weight>()
                    .filter { c.inPeriod(it.timestamp) }
                    .sortedByDescending { it.timestamp }
                    .take(RECENT_ROWS)
                    .map { log ->
                        val kg = UnitConversions.convertWeight(log.weight, log.weightUnit, WeightUnit.KG)
                        TrendRow(
                            "${dateText(log.timestamp, c.zone)} · ${number(kg, 1)} kg",
                            log.height
                                ?.let {
                                    "${number(
                                        it,
                                        0,
                                    )} ${log.heightUnit?.name?.lowercase().orEmpty()}"
                                }.orEmpty(),
                        )
                    },
            emptyMessage = "",
        )
    }

    private fun temperature(c: BuildContext): TrendContent {
        val kind = "Temperatura · ${c.input.personName}"
        val unit = c.input.temperatureUnit
        val seriesC = ActivityStats.temperatureSeries(c.input.logs, TemperatureUnit.C).filter { c.inPeriod(it.time) }
        val summary =
            ActivityStats.summarize(seriesC) ?: return empty(kind, "Nessuna temperatura registrata nel periodo")
        val symbol = if (unit == TemperatureUnit.C) "°C" else "°F"

        fun show(celsius: Double) = UnitConversions.convertTemperature(celsius, TemperatureUnit.C, unit)
        val lo = minOf(36.0, floor(summary.min - 0.5))
        val hi = maxOf(ChartColors.FEVER_MAX_C, ceil(summary.max + 0.5))
        val last = "${number(show(summary.last), 1)} $symbol"
        val max = "${number(show(summary.max), 1)} $symbol"
        val points =
            seriesC.map {
                val label = "${dateTimeText(it.time, c.zone)} · ${number(show(it.value), 1)} $symbol"
                ChartPoint(it.time.toEpochMilli(), show(it.value), label)
            }
        return TrendContent(
            kind = kind,
            headline = number(show(summary.last), 1),
            unit = symbol,
            chip = "max $max · ${c.period.shortLabel()}",
            chart =
                TrendChart.Line(
                    points,
                    show(lo),
                    show(hi),
                    yTicks = (hi - lo).toInt().coerceIn(1, 6),
                    yDecimals = 0,
                    bands = feverBands(hi, ::show),
                    description = "Grafico della temperatura: ultima $last, massima $max",
                ),
            stats =
                listOf(
                    TrendStat("Ultima", last),
                    TrendStat("Massima", max),
                    TrendStat("Letture con febbre", seriesC.count { it.value >= FEVER_THRESHOLD_C }.toString()),
                ),
            rows = temperatureRows(c, unit, symbol),
            emptyMessage = "",
        )
    }

    private fun temperatureRows(
        c: BuildContext,
        unit: TemperatureUnit,
        symbol: String,
    ): List<TrendRow> =
        c.input.logs
            .filterIsInstance<ActivityLog.Temperature>()
            .filter { c.inPeriod(it.timestamp) }
            .sortedByDescending { it.timestamp }
            .take(RECENT_ROWS)
            .map { log ->
                val value = UnitConversions.convertTemperature(log.temperature, log.unit, unit)
                TrendRow("${dateTimeText(log.timestamp, c.zone)} · ${number(value, 1)} $symbol", log.method.label())
            }

    private fun diapers(c: BuildContext): TrendContent {
        val kind = "Pannolini · ${c.input.personName}"
        val days = ActivityStats.diapersPerDay(c.input.logs, c.startDate, c.today, c.zone)
        val counts = days.map { it.wet + it.dirty + it.both }
        if (counts.all { it == 0 }) return empty(kind, "Nessun pannolino registrato nel periodo")
        val today = days.last()
        val slots = c.barSlots(days, { it.date }) { listOf(it.wet, it.dirty, it.both) }
        val avg = counts.average()
        return TrendContent(
            kind = kind,
            headline = counts.last().toString(),
            unit = "oggi",
            chip = "media ${number(avg, 1)} al giorno",
            chart =
                TrendChart.Bars(
                    slots,
                    listOf("Pipì", "Pupù", "Entrambi"),
                    description =
                        "Grafico dei pannolini ${barsGranularity(days.size)}, " +
                            "oggi ${counts.last()}, media ${number(avg, 1)}",
                ),
            stats =
                listOf(
                    TrendStat("Oggi", (today.wet + today.dirty + today.both).toString()),
                    TrendStat("Media", number(avg, 1)),
                    TrendStat("Pupù/giorno", number(days.sumOf { it.dirty + it.both } / days.size.toDouble(), 1)),
                ),
            rows =
                c.input.logs
                    .filterIsInstance<ActivityLog.Diaper>()
                    .filter { c.inPeriod(it.timestamp) }
                    .sortedByDescending { it.timestamp }
                    .take(RECENT_ROWS)
                    .map { TrendRow(dateTimeText(it.timestamp, c.zone), it.diaperType.label()) },
            emptyMessage = "",
        )
    }

    private fun meals(c: BuildContext): TrendContent {
        val kind = "Pasti · ${c.input.personName}"
        val days = ActivityStats.mealsPerDay(c.input.logs, c.startDate, c.today, c.zone)
        if (days.all { it.total == 0 }) return empty(kind, "Nessun pasto registrato nel periodo")
        val withOther = days.any { it.other > 0 }
        val names = listOf("Seno", "Formula", "Solido") + if (withOther) listOf("Altro") else emptyList()
        val slots =
            c.barSlots(days, { it.date }) { day ->
                listOf(day.breast, day.formula, day.solid) + if (withOther) listOf(day.other) else emptyList()
            }
        val breastAvg = days.sumOf { it.breast } / days.size.toDouble()
        val formulaAvg = days.sumOf { it.formula } / days.size.toDouble()
        return TrendContent(
            kind = kind,
            headline = days.last().total.toString(),
            unit = "oggi",
            chip = "seno ${number(breastAvg, 1)} · formula ${number(formulaAvg, 1)} al giorno",
            chart =
                TrendChart.Bars(
                    slots,
                    names,
                    description = "Grafico dei pasti ${barsGranularity(days.size)}, oggi ${days.last().total}",
                ),
            stats =
                listOf(
                    TrendStat("Oggi", days.last().total.toString()),
                    TrendStat("Seno/giorno", number(breastAvg, 1)),
                    TrendStat("Formula/giorno", number(formulaAvg, 1)),
                ),
            rows =
                c.input.logs
                    .filterIsInstance<ActivityLog.Meal>()
                    .filter { c.inPeriod(it.timestamp) }
                    .sortedByDescending { it.timestamp }
                    .take(RECENT_ROWS)
                    .map { TrendRow(dateTimeText(it.timestamp, c.zone), it.describe()) },
            emptyMessage = "",
        )
    }

    private fun sleep(c: BuildContext): TrendContent {
        val kind = "Sonno · ${c.input.personName}"
        val perDay = ActivityStats.sleepPerDay(c.input.logs, c.startDate, c.today, c.zone)
        if (perDay.all { it.totalHours == 0.0 }) return empty(kind, "Nessun sonno registrato nel periodo")
        val complete = perDay.dropLast(1).filter { it.totalHours > 0 }
        val yesterday = perDay.dropLast(1).lastOrNull()
        val yesterdayText = yesterday?.let { durationText(it.totalHours) } ?: "—"
        return TrendContent(
            kind = kind,
            headline = yesterdayText,
            unit = if (yesterday != null) "ieri" else null,
            chip =
                complete
                    .takeIf {
                        it.isNotEmpty()
                    }?.let { "media ${durationText(averageOf(it) { d -> d.totalHours })} al giorno" },
            chart =
                TrendChart.Sleep(
                    sleepRows(c),
                    description =
                        if (perDay.size > MAX_TIMELINE_DAYS) {
                            "Timeline del sonno, ultimi $MAX_TIMELINE_DAYS giorni"
                        } else {
                            "Timeline del sonno per giorno"
                        },
                ),
            stats =
                listOf(
                    TrendStat("Ieri", yesterdayText),
                    TrendStat(
                        "Notte (media)",
                        complete.takeIf { it.isNotEmpty() }?.let { durationText(averageOf(it) { d -> d.nightHours }) }
                            ?: "—",
                    ),
                    TrendStat(
                        "Pisolini (media)",
                        complete.takeIf { it.isNotEmpty() }?.let { durationText(averageOf(it) { d -> d.napHours }) }
                            ?: "—",
                    ),
                ),
            rows =
                sleepIntervals(c.input.logs)
                    .filter { c.inPeriod(it.first) }
                    .sortedByDescending { it.first }
                    .take(RECENT_ROWS)
                    .map { (start, end) ->
                        TrendRow(
                            "${dateTimeText(start, c.zone)} → ${timeText(end, c.zone)}",
                            durationText(Duration.between(start, end).toMinutes() / 60.0),
                        )
                    },
            emptyMessage = "",
        )
    }

    private fun sleepRows(c: BuildContext): List<TimelineRow> {
        val segments = SleepSegments.perDay(c.input.logs, c.startDate, c.today, c.zone).takeLast(MAX_TIMELINE_DAYS)
        return segments.mapIndexed { index, day ->
            val showLabel = c.period == ChartPeriod.WEEK || (segments.lastIndex - index) % MONTH_LABEL_STEP == 0
            val label = if (c.period == ChartPeriod.WEEK) weekdayShort(day.date.dayOfWeek) else dayText(day.date)
            TimelineRow(
                label = if (showLabel) label else "",
                segments = day.segments,
                total = if (showLabel && day.totalHours > 0) durationText(day.totalHours) else "",
            )
        }
    }

    private fun therapy(c: BuildContext): TrendContent {
        val kind = "Terapia · ${c.input.personName}"
        val inPeriod =
            c.input.doses
                .filter { c.inPeriod(it.log.scheduledTime) && !it.log.scheduledTime.isAfter(c.endOfToday) }
                .sortedBy { it.log.scheduledTime }
        val adherence = ActivityStats.adherence(inPeriod.map { it.log }, c.from, c.now, c.now)
        val percent = adherence.percent ?: return empty(kind, "Nessuna dose registrata nel periodo")
        val dots =
            inPeriod.takeLast(MAX_DOSE_DOTS).map { dose ->
                val state = dose.state(c.now)
                DoseDot(state, "${dateTimeText(dose.log.scheduledTime, c.zone)}, ${state.label()}")
            }
        return TrendContent(
            kind = kind,
            headline = percent.toString(),
            unit = "%",
            chip = "${adherence.taken} di ${adherence.total} dosi",
            chart =
                TrendChart.Doses(
                    dots,
                    description = "Aderenza: $percent%, ${adherence.taken} prese su ${adherence.total}",
                ),
            stats =
                listOf(
                    TrendStat("Aderenza", "$percent %"),
                    TrendStat("Saltate", adherence.skipped.toString()),
                    TrendStat("Non registrate", adherence.missed.toString()),
                ),
            rows =
                inPeriod
                    .filter { it.state(c.now) != DoseState.UPCOMING }
                    .takeLast(RECENT_ROWS)
                    .reversed()
                    .map {
                        TrendRow(
                            "${dateTimeText(it.log.scheduledTime, c.zone)} · ${it.medicationName}",
                            it.state(c.now).label(),
                        )
                    },
            emptyMessage = "",
        )
    }

    private fun empty(
        kind: String,
        message: String,
    ) = TrendContent(kind, "—", null, null, null, emptyList(), emptyList(), message)
}

/** Parametri comuni di un build: periodo → intervallo di giorni e istanti. */
private class BuildContext(
    val input: TrendInput,
    val period: ChartPeriod,
    val now: Instant,
    val zone: ZoneId,
) {
    val today: LocalDate = now.atZone(zone).toLocalDate()
    val endOfToday: Instant =
        today
            .plusDays(1)
            .atStartOfDay(zone)
            .toInstant()
            .minusMillis(1)

    /** Primo giorno: per [ChartPeriod.ALL] il più vecchio fra log e dosi (almeno oggi). */
    val startDate: LocalDate =
        period.startDate(today)
            ?: listOfNotNull(
                input.logs.minOfOrNull { it.timestamp },
                input.doses.minOfOrNull { it.log.scheduledTime },
            ).minOrNull()?.atZone(zone)?.toLocalDate()
            ?: today
    val from: Instant = startDate.atStartOfDay(zone).toInstant()

    fun inPeriod(time: Instant): Boolean = !time.isBefore(from)

    /** Una barra per giorno; oltre [WEEKLY_FROM_DAYS] giorni una per settimana (somma), ancorata a oggi. */
    fun <T> barSlots(
        days: List<T>,
        date: (T) -> LocalDate,
        values: (T) -> List<Int>,
    ): List<BarSlot> =
        if (days.size <= WEEKLY_FROM_DAYS) {
            days.map { BarSlot(slotLabel(date(it)), fullLabel(date(it)), values(it)) }
        } else {
            days
                .asReversed()
                .chunked(DAYS_PER_WEEK)
                .asReversed()
                .map { newestFirst ->
                    val week = newestFirst.asReversed()
                    val first = date(week.first())
                    BarSlot(
                        dayText(first),
                        "sett. dal ${dayText(first)}",
                        week.map(values).reduce { a, b -> a.zip(b) { x, y -> x + y } },
                    )
                }
        }

    fun slotLabel(date: LocalDate): String =
        if (period == ChartPeriod.WEEK) weekdayNarrow(date.dayOfWeek) else date.dayOfMonth.toString()

    fun fullLabel(date: LocalDate): String = "${weekdayShort(date.dayOfWeek)} ${dayText(date)}"
}

private fun barsGranularity(dayCount: Int): String = if (dayCount > WEEKLY_FROM_DAYS) "per settimana" else "per giorno"

private fun DoseEntry.state(now: Instant): DoseState =
    when (log.status) {
        MedicationStatus.TAKEN -> DoseState.TAKEN
        MedicationStatus.SKIPPED -> DoseState.SKIPPED
        MedicationStatus.PENDING -> if (log.scheduledTime.isBefore(now)) DoseState.MISSED else DoseState.UPCOMING
    }

private fun DoseState.label(): String =
    when (this) {
        DoseState.TAKEN -> "presa"
        DoseState.SKIPPED -> "saltata"
        DoseState.MISSED -> "non registrata"
        DoseState.UPCOMING -> "prevista"
    }

private fun MeasurementMethod?.label(): String =
    when (this) {
        MeasurementMethod.AXILLARY -> "ascellare"
        MeasurementMethod.RECTAL -> "rettale"
        MeasurementMethod.EAR -> "auricolare"
        MeasurementMethod.FOREHEAD -> "fronte"
        null -> ""
    }

private fun DiaperType.label(): String =
    when (this) {
        DiaperType.WET -> "pipì"
        DiaperType.DIRTY -> "pupù"
        DiaperType.BOTH -> "pipì e pupù"
        DiaperType.DRY -> "asciutto"
    }

private fun ActivityLog.Meal.describe(): String {
    val type =
        when (mealType) {
            MealType.BREAST -> "seno"
            MealType.FORMULA -> "formula"
            MealType.SOLID -> "solido"
            null -> "pasto"
        }
    val quantity =
        if (amount != null &&
            amountUnit != null
        ) {
            " · ${number(amount, 0)} ${amountUnit.name.lowercase()}"
        } else {
            ""
        }
    return type + quantity
}

private fun <T> averageOf(
    items: List<T>,
    selector: (T) -> Double,
): Double = items.map(selector).average()

/** Fasce febbre: normale 36,1–37,5, febbricola 37,5–38, febbre 38–[hiCelsius]; [show] converte nell'unità scelta. */
private fun feverBands(
    hiCelsius: Double,
    show: (Double) -> Double,
): List<ChartBand> =
    listOf(
        ChartBand(show(ChartColors.NORMAL_MIN_C), show(ChartColors.NORMAL_MAX_C), "normale", BandLevel.NORMAL),
        ChartBand(show(ChartColors.NORMAL_MAX_C), show(ChartColors.LOW_GRADE_MAX_C), "febbricola", BandLevel.LOW_GRADE),
        ChartBand(show(ChartColors.LOW_GRADE_MAX_C), show(hiCelsius), "febbre", BandLevel.FEVER),
    )
