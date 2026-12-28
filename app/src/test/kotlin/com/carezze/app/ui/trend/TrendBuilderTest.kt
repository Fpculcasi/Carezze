package com.fpculcasi.carezze.ui.trend

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.MealType
import com.fpculcasi.carezze.domain.model.MedicationLog
import com.fpculcasi.carezze.domain.model.MedicationStatus
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.WeightUnit
import com.fpculcasi.carezze.domain.usecase.stats.ChartPeriod
import com.fpculcasi.carezze.ui.components.charts.DoseState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class TrendBuilderTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 3, 10)
    private val now: Instant = today.atTime(12, 0).atZone(zone).toInstant()

    private fun at(
        daysAgo: Long,
        hour: Int,
        minute: Int = 0,
    ): Instant =
        today
            .minusDays(daysAgo)
            .atTime(hour, minute)
            .atZone(zone)
            .toInstant()

    private fun input(
        logs: List<ActivityLog> = emptyList(),
        doses: List<DoseEntry> = emptyList(),
        unit: TemperatureUnit = TemperatureUnit.C,
    ) = TrendInput("Vicky", logs, doses, unit)

    private fun build(
        metric: TrendMetric,
        input: TrendInput,
        period: ChartPeriod = metric.defaultPeriod,
    ) = TrendBuilder.build(metric, period, input, now, zone)

    private fun weight(
        time: Instant,
        kg: Double,
    ) = ActivityLog.Weight("w$time", "p", time, "u", kg, WeightUnit.KG, null, null, null)

    private fun temp(
        time: Instant,
        celsius: Double,
    ) = ActivityLog.Temperature("t$time", "p", time, "u", celsius, TemperatureUnit.C, null, null)

    private fun dose(
        time: Instant,
        status: MedicationStatus,
    ) = DoseEntry(MedicationLog("d$time", "th", "m", time, null, status, null), "Antibiotico", "Amoxicillina")

    @Test
    fun `weight shows last value, delta and chart limited to the period`() {
        val logs = listOf(weight(at(120, 9), 5.0), weight(at(60, 9), 6.0), weight(at(1, 9), 6.8))

        val content = build(TrendMetric.WEIGHT, input(logs), ChartPeriod.QUARTER)

        assertEquals("6,8", content.headline)
        assertEquals("kg", content.unit)
        assertEquals("+0,8 kg · 90 g", content.chip)
        assertEquals(2, (content.chart as TrendChart.Line).points.size)
        assertEquals("Peso · Vicky", content.kind)
    }

    @Test
    fun `weight with no data has no chart and an empty message`() {
        val content = build(TrendMetric.WEIGHT, input())

        assertNull(content.chart)
        assertEquals("—", content.headline)
        assertTrue(content.emptyMessage.isNotBlank())
    }

    @Test
    fun `temperature converts to fahrenheit and counts fevers`() {
        val logs = listOf(temp(at(2, 8), 36.8), temp(at(1, 8), 38.5), temp(at(0, 7), 37.0))

        val content = build(TrendMetric.TEMPERATURE, input(logs, unit = TemperatureUnit.F))

        assertEquals("98,6", content.headline)
        assertEquals("°F", content.unit)
        assertEquals("1", content.stats.last().value)
        val chart = content.chart as TrendChart.Line
        assertEquals(3, chart.bands.size)
        assertEquals(98.6, chart.points.last().value, 0.01)
    }

    @Test
    fun `diaper bars cover the week and headline is today's count`() {
        val logs =
            listOf(
                ActivityLog.Diaper("a", "p", at(0, 8), "u", DiaperType.WET, null),
                ActivityLog.Diaper("b", "p", at(0, 9), "u", DiaperType.DIRTY, null),
                ActivityLog.Diaper("c", "p", at(1, 9), "u", DiaperType.BOTH, null),
            )

        val content = build(TrendMetric.DIAPER, input(logs))

        val chart = content.chart as TrendChart.Bars
        assertEquals(7, chart.slots.size)
        assertEquals(listOf(1, 1, 0), chart.slots.last().values)
        assertEquals("2", content.headline)
        assertEquals("oggi", content.unit)
    }

    @Test
    fun `meals add an Altro series only when some meal has no type`() {
        val typed = listOf(ActivityLog.Meal("a", "p", at(0, 8), "u", null, null, MealType.BREAST, null))
        val untyped = typed + ActivityLog.Meal("b", "p", at(0, 9), "u", null, null, null, null)

        assertEquals(3, (build(TrendMetric.MEAL, input(typed)).chart as TrendChart.Bars).seriesNames.size)
        assertEquals(4, (build(TrendMetric.MEAL, input(untyped)).chart as TrendChart.Bars).seriesNames.size)
    }

    @Test
    fun `sleep headline is yesterday's total`() {
        val logs =
            listOf(
                ActivityLog.SleepStart("s1", "p", at(2, 21), "u"),
                ActivityLog.SleepEnd("e1", "p", at(1, 7), "u"),
            )

        val content = build(TrendMetric.SLEEP, input(logs))

        // 21:00→24:00 (ieri-2) + 00:00→07:00 (ieri): ieri = 7 h
        assertEquals("7 h 00", content.headline)
        assertEquals("ieri", content.unit)
        assertNotNull(content.chart)
    }

    @Test
    fun `therapy computes adherence and dot states`() {
        val doses =
            listOf(
                dose(at(2, 8), MedicationStatus.TAKEN),
                dose(at(1, 8), MedicationStatus.SKIPPED),
                dose(at(0, 8), MedicationStatus.PENDING),
                dose(at(0, 20), MedicationStatus.PENDING),
            )

        val content = build(TrendMetric.THERAPY, input(doses = doses))

        val chart = content.chart as TrendChart.Doses
        assertEquals(
            listOf(DoseState.TAKEN, DoseState.SKIPPED, DoseState.MISSED, DoseState.UPCOMING),
            chart.doses.map {
                it.state
            },
        )
        assertEquals("33", content.headline)
        assertEquals("1 di 3 dosi", content.chip)
    }

    @Test
    fun `every metric offers the Tutto period`() {
        assertTrue(TrendMetric.entries.all { ChartPeriod.ALL in it.periods })
    }

    @Test
    fun `therapy with Tutto counts old doses even without activity logs`() {
        val doses =
            listOf(
                dose(at(400, 8), MedicationStatus.TAKEN),
                dose(at(1, 8), MedicationStatus.SKIPPED),
            )

        val content = build(TrendMetric.THERAPY, input(doses = doses), ChartPeriod.ALL)

        assertEquals("50", content.headline)
        assertEquals("1 di 2 dosi", content.chip)
    }

    @Test
    fun `diaper Tutto beyond 90 days groups bars by week and keeps the totals`() {
        val logs =
            listOf(
                ActivityLog.Diaper("a", "p", at(0, 8), "u", DiaperType.WET, null),
                ActivityLog.Diaper("b", "p", at(1, 9), "u", DiaperType.DIRTY, null),
                ActivityLog.Diaper("c", "p", at(199, 9), "u", DiaperType.BOTH, null),
            )

        val content = build(TrendMetric.DIAPER, input(logs), ChartPeriod.ALL)

        val chart = content.chart as TrendChart.Bars
        // 200 giorni = 28 settimane piene (ancorate a oggi) + 4 giorni iniziali
        assertEquals(29, chart.slots.size)
        assertEquals(listOf(1, 1, 0), chart.slots.last().values)
        assertEquals(listOf(0, 0, 1), chart.slots.first().values)
        assertEquals(3, chart.slots.sumOf { it.values.sum() })
        assertEquals("1", content.headline)
    }

    @Test
    fun `diaper Tutto within 90 days stays one bar per day`() {
        val logs =
            listOf(
                ActivityLog.Diaper("a", "p", at(0, 8), "u", DiaperType.WET, null),
                ActivityLog.Diaper("b", "p", at(40, 9), "u", DiaperType.DIRTY, null),
            )

        val chart = build(TrendMetric.DIAPER, input(logs), ChartPeriod.ALL).chart as TrendChart.Bars

        assertEquals(41, chart.slots.size)
    }

    @Test
    fun `sleep Tutto draws at most the last 90 days`() {
        val logs =
            listOf(
                ActivityLog.SleepStart("s1", "p", at(199, 21), "u"),
                ActivityLog.SleepEnd("e1", "p", at(199, 23), "u"),
                ActivityLog.SleepStart("s2", "p", at(2, 21), "u"),
                ActivityLog.SleepEnd("e2", "p", at(1, 7), "u"),
            )

        val content = build(TrendMetric.SLEEP, input(logs), ChartPeriod.ALL)

        val chart = content.chart as TrendChart.Sleep
        assertEquals(90, chart.rows.size)
        assertEquals("7 h 00", content.headline)
    }

    @Test
    fun `formatting helpers use italian decimals and signs`() {
        assertEquals("+0,6", signed(0.6, 1))
        assertEquals("−0,6", signed(-0.6, 1))
        assertEquals("0,0", signed(0.0, 1))
        assertEquals("13 h 20", durationText(13 + 20 / 60.0))
        assertEquals("55 min", durationText(55 / 60.0))
        assertEquals("+15 min", signedDuration(0.25))
    }
}
