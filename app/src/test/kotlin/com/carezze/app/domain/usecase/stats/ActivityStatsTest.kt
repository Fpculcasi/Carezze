package com.fpculcasi.carezze.domain.usecase.stats

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.HeightUnit
import com.fpculcasi.carezze.domain.model.MealType
import com.fpculcasi.carezze.domain.model.MedicationLog
import com.fpculcasi.carezze.domain.model.MedicationStatus
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.WeightUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class ActivityStatsTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val day1 = LocalDate.of(2026, 3, 10)
    private val day2 = day1.plusDays(1)

    private fun at(
        date: LocalDate,
        hour: Int,
        minute: Int = 0,
    ): Instant = date.atTime(hour, minute).atZone(zone).toInstant()

    private fun weight(
        time: Instant,
        value: Double,
        unit: WeightUnit = WeightUnit.KG,
        height: Double? = null,
        heightUnit: HeightUnit? = null,
    ) = ActivityLog.Weight("w$time", "p", time, "u", value, unit, height, heightUnit, null)

    private fun temp(
        time: Instant,
        value: Double,
        unit: TemperatureUnit = TemperatureUnit.C,
    ) = ActivityLog.Temperature("t$time", "p", time, "u", value, unit, null, null)

    private fun diaper(
        time: Instant,
        type: DiaperType,
    ) = ActivityLog.Diaper("d$time", "p", time, "u", type, null)

    private fun meal(
        time: Instant,
        type: MealType?,
    ) = ActivityLog.Meal("m$time", "p", time, "u", null, null, type, null)

    private fun sleepStart(time: Instant) = ActivityLog.SleepStart("s$time", "p", time, "u")

    private fun sleepEnd(time: Instant) = ActivityLog.SleepEnd("e$time", "p", time, "u")

    private fun dose(
        time: Instant,
        status: MedicationStatus,
    ) = MedicationLog("l$time", "t", "m", time, null, status, "u")

    @Test
    fun `weight series is sorted and converted to the requested unit`() {
        val logs = listOf(weight(at(day2, 9), 7.0), weight(at(day1, 9), 11.0, WeightUnit.LB))

        val series = ActivityStats.weightSeries(logs, WeightUnit.KG)

        assertEquals(listOf(at(day1, 9), at(day2, 9)), series.map { it.time })
        assertEquals(4.99, series[0].value, 0.01)
        assertEquals(7.0, series[1].value, 0.0)
    }

    @Test
    fun `height series skips weights without height and converts inches`() {
        val logs =
            listOf(
                weight(at(day1, 9), 5.0),
                weight(at(day2, 9), 6.0, height = 20.0, heightUnit = HeightUnit.IN),
            )

        val series = ActivityStats.heightSeries(logs, HeightUnit.CM)

        assertEquals(1, series.size)
        assertEquals(50.8, series[0].value, 0.001)
    }

    @Test
    fun `temperature converts between celsius and fahrenheit`() {
        val logs = listOf(temp(at(day1, 8), 100.4, TemperatureUnit.F), temp(at(day1, 9), 37.0))

        val series = ActivityStats.temperatureSeries(logs, TemperatureUnit.C)

        assertEquals(38.0, series[0].value, 0.01)
        assertEquals(98.6, UnitConversions.convertTemperature(37.0, TemperatureUnit.C, TemperatureUnit.F), 0.001)
    }

    @Test
    fun `summarize returns min max average first last and delta`() {
        val series = listOf(5.0, 7.0, 6.0).mapIndexed { i, v -> SeriesPoint(at(day1, i), v) }

        val summary = ActivityStats.summarize(series)!!

        assertEquals(5.0, summary.min, 0.0)
        assertEquals(7.0, summary.max, 0.0)
        assertEquals(6.0, summary.average, 0.0)
        assertEquals(1.0, summary.delta, 0.0)
        assertNull(ActivityStats.summarize(emptyList()))
    }

    @Test
    fun `diapers per day counts by type and fills empty days with zero`() {
        val logs =
            listOf(
                diaper(at(day1, 8), DiaperType.WET),
                diaper(at(day1, 12), DiaperType.WET),
                diaper(at(day1, 15), DiaperType.BOTH),
                diaper(at(day1.plusDays(2), 7), DiaperType.DIRTY),
            )

        val result = ActivityStats.diapersPerDay(logs, day1, day1.plusDays(2), zone)

        assertEquals(3, result.size)
        assertEquals(DiaperDayCounts(2, 0, 1, 0), result[0].counts())
        assertEquals(0, result[1].total)
        assertEquals(1, result[2].dirty)
    }

    @Test
    fun `meals per day groups by type and counts untyped as other`() {
        val logs =
            listOf(
                meal(at(day1, 8), MealType.BREAST),
                meal(at(day1, 11), MealType.FORMULA),
                meal(at(day1, 13), null),
            )

        val result = ActivityStats.mealsPerDay(logs, day1, day1, zone).single()

        assertEquals(1, result.breast)
        assertEquals(1, result.formula)
        assertEquals(1, result.other)
        assertEquals(3, result.total)
    }

    @Test
    fun `sleep across midnight is split between days and classified as night`() {
        val logs = listOf(sleepStart(at(day1, 22)), sleepEnd(at(day2, 6)))

        val result = ActivityStats.sleepPerDay(logs, day1, day2, zone)

        assertEquals(2.0, result[0].nightHours, 0.0)
        assertEquals(6.0, result[1].nightHours, 0.0)
        assertEquals(0.0, result[0].napHours + result[1].napHours, 0.0)
    }

    @Test
    fun `daytime sleep counts as nap and open or orphan events are ignored`() {
        val logs =
            listOf(
                sleepEnd(at(day1, 7)),
                sleepStart(at(day1, 13)),
                sleepEnd(at(day1, 14, 30)),
                sleepStart(at(day1, 23)),
            )

        val result = ActivityStats.sleepPerDay(logs, day1, day1, zone).single()

        assertEquals(1.5, result.napHours, 0.0)
        assertEquals(0.0, result.nightHours, 0.0)
    }

    @Test
    fun `adherence counts taken skipped and overdue pending`() {
        val now = at(day2, 12)
        val logs =
            listOf(
                dose(at(day1, 8), MedicationStatus.TAKEN),
                dose(at(day1, 16), MedicationStatus.TAKEN),
                dose(at(day1, 20), MedicationStatus.SKIPPED),
                dose(at(day2, 8), MedicationStatus.PENDING),
                dose(at(day2, 20), MedicationStatus.PENDING),
            )

        val result = ActivityStats.adherence(logs, at(day1, 0), at(day2, 23), now)

        assertEquals(Adherence(taken = 2, skipped = 1, missed = 1), result)
        assertEquals(50, result.percent)
        assertNull(ActivityStats.adherence(emptyList(), at(day1, 0), at(day2, 23), now).percent)
    }

    @Test
    fun `chart period start date includes today and all has no start`() {
        assertEquals(day1.minusDays(6), ChartPeriod.WEEK.startDate(day1))
        assertNull(ChartPeriod.ALL.startDate(day1))
    }

    private data class DiaperDayCounts(
        val wet: Int,
        val dirty: Int,
        val both: Int,
        val dry: Int,
    )

    private fun DiaperDay.counts() = DiaperDayCounts(wet, dirty, both, dry)
}
