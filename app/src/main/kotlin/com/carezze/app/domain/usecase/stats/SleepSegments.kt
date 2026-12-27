package com.fpculcasi.carezze.domain.usecase.stats

import com.fpculcasi.carezze.domain.model.ActivityLog
import java.time.LocalDate
import java.time.ZoneId

/** Tratto di sonno dentro un giorno, in ore dalla mezzanotte (0–24); [night] = dentro 20:00–08:00. */
data class SleepSegment(
    val startHour: Double,
    val endHour: Double,
    val night: Boolean,
) {
    val hours: Double get() = endHour - startHour
}

data class SleepSegmentsDay(
    val date: LocalDate,
    val segments: List<SleepSegment>,
) {
    val totalHours: Double get() = segments.sumOf { it.hours }
}

/** Dati per la timeline del sonno (5.7.12): stessi intervalli e stessa soglia notte di [ActivityStats.sleepPerDay]. */
object SleepSegments {
    fun perDay(
        logs: List<ActivityLog>,
        from: LocalDate,
        to: LocalDate,
        zone: ZoneId,
    ): List<SleepSegmentsDay> {
        val intervals = sleepIntervals(logs)
        return generateSequence(from) { it.plusDays(1) }
            .takeWhile { !it.isAfter(to) }
            .map { date ->
                val dayStart = date.atStartOfDay(zone)
                val dayEnd = date.plusDays(1).atStartOfDay(zone)
                val cuts = listOf(0.0, NIGHT_END_HOUR.toDouble(), NIGHT_START_HOUR.toDouble(), HOURS_PER_DAY)
                val segments =
                    intervals.flatMap { (start, end) ->
                        val s = later(start.atZone(zone), dayStart)
                        val e = earlier(end.atZone(zone), dayEnd)
                        if (!e.isAfter(s)) return@flatMap emptyList()
                        val sh = (s.toInstant().toEpochMilli() - dayStart.toInstant().toEpochMilli()) / MILLIS_PER_HOUR
                        val eh = (e.toInstant().toEpochMilli() - dayStart.toInstant().toEpochMilli()) / MILLIS_PER_HOUR
                        cuts.zipWithNext().mapNotNull { (a, b) ->
                            val lo = maxOf(sh, a)
                            val hi = minOf(eh, b)
                            if (hi >
                                lo
                            ) {
                                SleepSegment(lo, hi, night = a < NIGHT_END_HOUR || a >= NIGHT_START_HOUR)
                            } else {
                                null
                            }
                        }
                    }
                SleepSegmentsDay(date, segments)
            }.toList()
    }

    private const val HOURS_PER_DAY = 24.0
    private const val MILLIS_PER_HOUR = 3_600_000.0
}
