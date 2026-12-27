package com.fpculcasi.carezze.ui.trend

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val IT: Locale = Locale.ITALIAN
private const val MINUS = "−"
private const val MINUTES_PER_HOUR = 60

internal fun number(
    value: Double,
    decimals: Int,
): String = String.format(IT, "%.${decimals}f", value)

/** Numero con segno esplicito ("+0,6" / "−0,6" / "0,0"). */
internal fun signed(
    value: Double,
    decimals: Int,
): String {
    val text = number(abs(value), decimals)
    val isZero = text.all { it == '0' || it == ',' }
    return when {
        isZero -> text
        value > 0 -> "+$text"
        else -> "$MINUS$text"
    }
}

internal fun dateText(
    instant: Instant,
    zone: ZoneId,
): String = DateTimeFormatter.ofPattern("dd/MM", IT).withZone(zone).format(instant)

internal fun dateTimeText(
    instant: Instant,
    zone: ZoneId,
): String = DateTimeFormatter.ofPattern("dd/MM HH:mm", IT).withZone(zone).format(instant)

internal fun timeText(
    instant: Instant,
    zone: ZoneId,
): String = DateTimeFormatter.ofPattern("HH:mm", IT).withZone(zone).format(instant)

internal fun dayText(date: LocalDate): String = DateTimeFormatter.ofPattern("dd/MM", IT).format(date)

internal fun weekdayShort(day: DayOfWeek): String =
    day.getDisplayName(TextStyle.SHORT, IT).replaceFirstChar { it.uppercase() }

internal fun weekdayNarrow(day: DayOfWeek): String = day.getDisplayName(TextStyle.NARROW, IT).uppercase()

/** "13 h 20", "55 min", "0 min". */
internal fun durationText(hours: Double): String {
    val totalMinutes = (hours * MINUTES_PER_HOUR).roundToInt()
    val h = totalMinutes / MINUTES_PER_HOUR
    val m = totalMinutes % MINUTES_PER_HOUR
    return if (h == 0) "$m min" else "$h h ${m.toString().padStart(2, '0')}"
}

/** Variazione di durata con segno: "+15 min", "−1 h 05". */
internal fun signedDuration(hours: Double): String {
    val text = durationText(abs(hours))
    return when {
        text == "0 min" -> text
        hours > 0 -> "+$text"
        else -> "$MINUS$text"
    }
}
