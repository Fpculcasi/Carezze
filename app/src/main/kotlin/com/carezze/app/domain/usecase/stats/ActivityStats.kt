package com.fpculcasi.carezze.domain.usecase.stats

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.HeightUnit
import com.fpculcasi.carezze.domain.model.MealType
import com.fpculcasi.carezze.domain.model.MedicationLog
import com.fpculcasi.carezze.domain.model.MedicationStatus
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.WeightUnit
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.roundToInt

/** Periodi selezionabili nei grafici; `days == null` = tutto lo storico. */
enum class ChartPeriod(
    val days: Int?,
) {
    WEEK(7),
    MONTH(30),
    QUARTER(90),
    HALF_YEAR(180),
    ALL(null),
    ;

    /** Primo giorno incluso (oggi compreso) oppure null per [ALL]. */
    fun startDate(today: LocalDate): LocalDate? = days?.let { today.minusDays(it - 1L) }
}

data class SeriesPoint(
    val time: Instant,
    val value: Double,
)

data class SeriesSummary(
    val min: Double,
    val max: Double,
    val average: Double,
    val first: Double,
    val last: Double,
) {
    val delta: Double get() = last - first
}

data class DiaperDay(
    val date: LocalDate,
    val wet: Int,
    val dirty: Int,
    val both: Int,
    val dry: Int,
) {
    val total: Int get() = wet + dirty + both + dry
}

data class MealDay(
    val date: LocalDate,
    val breast: Int,
    val formula: Int,
    val solid: Int,
    val other: Int,
) {
    val total: Int get() = breast + formula + solid + other
}

/** Ore di sonno del giorno: [nightHours] = parte tra le 20:00 e le 08:00, [napHours] = il resto. */
data class SleepDay(
    val date: LocalDate,
    val nightHours: Double,
    val napHours: Double,
) {
    val totalHours: Double get() = nightHours + napHours
}

data class Adherence(
    val taken: Int,
    val skipped: Int,
    val missed: Int,
) {
    val total: Int get() = taken + skipped + missed

    /** Percentuale di dosi prese, null se non ci sono dosi nel periodo. */
    val percent: Int? get() = if (total == 0) null else (taken * PERCENT / total.toDouble()).roundToInt()
}

/**
 * Aggregazioni pure (nessun I/O) per i grafici «Andamento» (5.7.11).
 * Il giorno è sempre un [LocalDate] nel [ZoneId] indicato, così i test sono deterministici.
 */
object ActivityStats {
    fun weightSeries(
        logs: List<ActivityLog>,
        unit: WeightUnit,
    ): List<SeriesPoint> =
        logs
            .filterIsInstance<ActivityLog.Weight>()
            .map { SeriesPoint(it.timestamp, UnitConversions.convertWeight(it.weight, it.weightUnit, unit)) }
            .sortedBy { it.time }

    /** Altezza opzionale (serie secondaria del peso): solo i log che la riportano. */
    fun heightSeries(
        logs: List<ActivityLog>,
        unit: HeightUnit,
    ): List<SeriesPoint> =
        logs
            .filterIsInstance<ActivityLog.Weight>()
            .mapNotNull { log ->
                val height = log.height ?: return@mapNotNull null
                val from = log.heightUnit ?: return@mapNotNull null
                SeriesPoint(log.timestamp, UnitConversions.convertHeight(height, from, unit))
            }.sortedBy { it.time }

    fun temperatureSeries(
        logs: List<ActivityLog>,
        unit: TemperatureUnit,
    ): List<SeriesPoint> =
        logs
            .filterIsInstance<ActivityLog.Temperature>()
            .map { SeriesPoint(it.timestamp, UnitConversions.convertTemperature(it.temperature, it.unit, unit)) }
            .sortedBy { it.time }

    fun summarize(series: List<SeriesPoint>): SeriesSummary? {
        if (series.isEmpty()) return null
        val values = series.map { it.value }
        return SeriesSummary(
            min = values.min(),
            max = values.max(),
            average = values.average(),
            first = values.first(),
            last = values.last(),
        )
    }

    fun diapersPerDay(
        logs: List<ActivityLog>,
        from: LocalDate,
        to: LocalDate,
        zone: ZoneId,
    ): List<DiaperDay> {
        val byDay = logs.filterIsInstance<ActivityLog.Diaper>().groupBy { it.timestamp.atZone(zone).toLocalDate() }
        return days(from, to).map { date ->
            val day = byDay[date].orEmpty()
            DiaperDay(
                date = date,
                wet = day.count { it.diaperType == DiaperType.WET },
                dirty = day.count { it.diaperType == DiaperType.DIRTY },
                both = day.count { it.diaperType == DiaperType.BOTH },
                dry = day.count { it.diaperType == DiaperType.DRY },
            )
        }
    }

    fun mealsPerDay(
        logs: List<ActivityLog>,
        from: LocalDate,
        to: LocalDate,
        zone: ZoneId,
    ): List<MealDay> {
        val byDay = logs.filterIsInstance<ActivityLog.Meal>().groupBy { it.timestamp.atZone(zone).toLocalDate() }
        return days(from, to).map { date ->
            val day = byDay[date].orEmpty()
            MealDay(
                date = date,
                breast = day.count { it.mealType == MealType.BREAST },
                formula = day.count { it.mealType == MealType.FORMULA },
                solid = day.count { it.mealType == MealType.SOLID },
                other = day.count { it.mealType == null },
            )
        }
    }

    /**
     * Ore di sonno per giorno. Ogni [ActivityLog.SleepStart] si accoppia con il successivo [ActivityLog.SleepEnd];
     * uno start senza fine (o una fine senza start) è ignorato; i sonni a cavallo di mezzanotte sono spezzati.
     */
    fun sleepPerDay(
        logs: List<ActivityLog>,
        from: LocalDate,
        to: LocalDate,
        zone: ZoneId,
    ): List<SleepDay> {
        val intervals = sleepIntervals(logs)
        return days(from, to).map { date ->
            val dayStart = date.atStartOfDay(zone)
            val dayEnd = date.plusDays(1).atStartOfDay(zone)
            var night = Duration.ZERO
            var total = Duration.ZERO
            for ((start, end) in intervals) {
                val s = later(start.atZone(zone), dayStart)
                val e = earlier(end.atZone(zone), dayEnd)
                if (!e.isAfter(s)) continue
                total += Duration.between(s, e)
                night += overlap(s, e, dayStart, date.atTime(NIGHT_END_HOUR, 0).atZone(zone))
                night += overlap(s, e, date.atTime(NIGHT_START_HOUR, 0).atZone(zone), dayEnd)
            }
            SleepDay(date, night.inHours(), (total - night).inHours())
        }
    }

    /** Aderenza sulle dosi con `scheduledTime` in [from, to]; PENDING già scadute (prima di [now]) = mancate. */
    fun adherence(
        logs: List<MedicationLog>,
        from: Instant,
        to: Instant,
        now: Instant,
    ): Adherence {
        val inRange = logs.filter { !it.scheduledTime.isBefore(from) && !it.scheduledTime.isAfter(to) }
        return Adherence(
            taken = inRange.count { it.status == MedicationStatus.TAKEN },
            skipped = inRange.count { it.status == MedicationStatus.SKIPPED },
            missed = inRange.count { it.status == MedicationStatus.PENDING && it.scheduledTime.isBefore(now) },
        )
    }

    private fun days(
        from: LocalDate,
        to: LocalDate,
    ): List<LocalDate> = generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.toList()
}

private const val PERCENT = 100
internal const val NIGHT_START_HOUR = 20
internal const val NIGHT_END_HOUR = 8
private const val MINUTES_PER_HOUR = 60.0

private fun Duration.inHours(): Double = toMinutes() / MINUTES_PER_HOUR

internal fun later(
    a: ZonedDateTime,
    b: ZonedDateTime,
): ZonedDateTime = if (a.isAfter(b)) a else b

internal fun earlier(
    a: ZonedDateTime,
    b: ZonedDateTime,
): ZonedDateTime = if (a.isBefore(b)) a else b

private fun overlap(
    aStart: ZonedDateTime,
    aEnd: ZonedDateTime,
    bStart: ZonedDateTime,
    bEnd: ZonedDateTime,
): Duration {
    val s = later(aStart, bStart)
    val e = earlier(aEnd, bEnd)
    return if (e.isAfter(s)) Duration.between(s, e) else Duration.ZERO
}

/** Conversioni di unità usate dalle serie (peso, altezza, temperatura). */
object UnitConversions {
    private const val LB_PER_KG = 2.2046226218
    private const val CM_PER_INCH = 2.54
    private const val F_PER_C_RATIO = 9.0 / 5.0
    private const val F_OFFSET = 32.0

    fun convertWeight(
        value: Double,
        from: WeightUnit,
        to: WeightUnit,
    ): Double =
        when {
            from == to -> value
            from == WeightUnit.KG -> value * LB_PER_KG
            else -> value / LB_PER_KG
        }

    fun convertHeight(
        value: Double,
        from: HeightUnit,
        to: HeightUnit,
    ): Double =
        when {
            from == to -> value
            from == HeightUnit.CM -> value / CM_PER_INCH
            else -> value * CM_PER_INCH
        }

    fun convertTemperature(
        value: Double,
        from: TemperatureUnit,
        to: TemperatureUnit,
    ): Double =
        when {
            from == to -> value
            from == TemperatureUnit.C -> value * F_PER_C_RATIO + F_OFFSET
            else -> (value - F_OFFSET) / F_PER_C_RATIO
        }
}

/** Coppie (inizio, fine) dei sonni: ogni `SleepStart` con il successivo `SleepEnd`; start/end orfani ignorati. */
internal fun sleepIntervals(logs: List<ActivityLog>): List<Pair<Instant, Instant>> {
    val result = mutableListOf<Pair<Instant, Instant>>()
    var openStart: Instant? = null
    logs
        .filter { it is ActivityLog.SleepStart || it is ActivityLog.SleepEnd }
        .sortedBy { it.timestamp }
        .forEach { log ->
            when (log) {
                is ActivityLog.SleepStart -> openStart = log.timestamp
                is ActivityLog.SleepEnd ->
                    openStart?.let {
                        result += it to log.timestamp
                        openStart = null
                    }
                else -> Unit
            }
        }
    return result
}
