package com.fpculcasi.carezze.ui.invitation

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** «23h 58m» / «12 min» / «meno di 1 min»; `null` se già scaduto. Pura (testata). */
internal fun formatRemaining(
    expiresAt: Instant,
    now: Instant = Instant.now(),
): String? {
    val d = Duration.between(now, expiresAt)
    if (d.isNegative || d.isZero) return null
    val minutes = d.toMinutes()
    return when {
        minutes >= 60 -> "${minutes / 60}h ${minutes % 60}m"
        minutes >= 1 -> "$minutes min"
        else -> "meno di 1 min"
    }
}

/** «27 dic 2026, 14:32» nel fuso del dispositivo. */
internal fun formatDateTime(
    instant: Instant,
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", locale).withZone(zone).format(instant)
