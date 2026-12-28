package com.fpculcasi.carezze.widget

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

object WidgetFormatters {
    private const val MINUTES_PER_HOUR = 60

    /** `135 → "2h 15min"`, `45 → "45 min"`, `120 → "2h"`. Il segno viene ignorato. */
    fun durationLabel(minutes: Long): String {
        val total = abs(minutes)
        val h = total / MINUTES_PER_HOUR
        val m = total % MINUTES_PER_HOUR
        return when {
            h == 0L -> "$m min"
            m == 0L -> "${h}h"
            else -> "${h}h ${m}min"
        }
    }

    fun timeLabel(
        instant: Instant,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = DateTimeFormatter.ofPattern("HH:mm").withZone(zone).format(instant)
}
