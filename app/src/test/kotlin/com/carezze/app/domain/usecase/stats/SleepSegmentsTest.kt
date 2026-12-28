package com.fpculcasi.carezze.domain.usecase.stats

import com.fpculcasi.carezze.domain.model.ActivityLog
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class SleepSegmentsTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val day1 = LocalDate.of(2026, 3, 10)
    private val day2 = day1.plusDays(1)

    private fun at(
        date: LocalDate,
        hour: Int,
    ): Instant = date.atTime(hour, 0).atZone(zone).toInstant()

    private fun start(time: Instant) = ActivityLog.SleepStart("s$time", "p", time, "u")

    private fun end(time: Instant) = ActivityLog.SleepEnd("e$time", "p", time, "u")

    @Test
    fun `night sleep across midnight yields an evening and a morning night segment`() {
        val logs = listOf(start(at(day1, 22)), end(at(day2, 6)))

        val result = SleepSegments.perDay(logs, day1, day2, zone)

        assertEquals(listOf(SleepSegment(22.0, 24.0, true)), result[0].segments)
        assertEquals(listOf(SleepSegment(0.0, 6.0, true)), result[1].segments)
    }

    @Test
    fun `sleep spanning the 08 and 20 boundaries is split into night and nap`() {
        val logs = listOf(start(at(day1, 6)), end(at(day1, 22)))

        val segments = SleepSegments.perDay(logs, day1, day1, zone).single().segments

        assertEquals(
            listOf(
                SleepSegment(6.0, 8.0, true),
                SleepSegment(8.0, 20.0, false),
                SleepSegment(20.0, 22.0, true),
            ),
            segments,
        )
    }

    @Test
    fun `hours match sleepPerDay and orphan start is ignored`() {
        val logs = listOf(start(at(day1, 13)), end(at(day1, 14)), start(at(day1, 23)))

        val timeline = SleepSegments.perDay(logs, day1, day1, zone).single()
        val stats = ActivityStats.sleepPerDay(logs, day1, day1, zone).single()

        assertEquals(stats.totalHours, timeline.totalHours, 1e-9)
        assertEquals(1.0, timeline.totalHours, 1e-9)
    }
}
