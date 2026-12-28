package com.fpculcasi.carezze.widget

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.ZoneId

class WidgetFormattersTest {
    @Test
    fun `durationLabel formats minutes only`() = assertEquals("45 min", WidgetFormatters.durationLabel(45))

    @Test
    fun `durationLabel formats whole hours`() = assertEquals("2h", WidgetFormatters.durationLabel(120))

    @Test
    fun `durationLabel formats hours and minutes`() = assertEquals("2h 15min", WidgetFormatters.durationLabel(135))

    @Test
    fun `durationLabel ignores sign`() = assertEquals("1h 5min", WidgetFormatters.durationLabel(-65))

    @Test
    fun `timeLabel uses the given zone`() =
        assertEquals(
            "11:30",
            WidgetFormatters.timeLabel(Instant.parse("2026-03-10T10:30:00Z"), ZoneId.of("Europe/Rome")),
        )
}
