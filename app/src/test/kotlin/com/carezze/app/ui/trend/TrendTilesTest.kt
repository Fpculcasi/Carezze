package com.fpculcasi.carezze.ui.trend

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.WeightUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class TrendTilesTest {
    private val zone: ZoneId = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 3, 10)
    private val now: Instant = today.atTime(12, 0).atZone(zone).toInstant()

    private fun at(
        daysAgo: Long,
        hour: Int,
    ): Instant =
        today
            .minusDays(daysAgo)
            .atTime(hour, 0)
            .atZone(zone)
            .toInstant()

    private fun tile(
        logs: List<ActivityLog>,
        metric: TrendMetric,
        unit: TemperatureUnit = TemperatureUnit.C,
    ) = TrendTiles.build(logs, unit, now, zone).first { it.metric == metric }

    @Test
    fun `without data every tile shows a dash and Nessun dato`() {
        val tiles = TrendTiles.build(emptyList(), TemperatureUnit.C, now, zone)

        assertEquals(4, tiles.size)
        assertTrue(tiles.all { it.headline == "—" && it.detail == "Nessun dato" && it.spark.isEmpty() })
    }

    @Test
    fun `weight tile shows last value and 30 day delta`() {
        val logs =
            listOf(
                ActivityLog.Weight("a", "p", at(20, 9), "u", 6.2, WeightUnit.KG, null, null, null),
                ActivityLog.Weight("b", "p", at(1, 9), "u", 6.8, WeightUnit.KG, null, null, null),
            )

        val tile = tile(logs, TrendMetric.WEIGHT)

        assertEquals("6,8", tile.headline)
        assertEquals("▲ +0,6 kg · 30 g", tile.detail)
        assertEquals(TileTone.POSITIVE, tile.tone)
    }

    @Test
    fun `temperature tile flags fever and shows week max`() {
        val logs =
            listOf(
                ActivityLog.Temperature("a", "p", at(1, 9), "u", 38.6, TemperatureUnit.C, null, null),
                ActivityLog.Temperature("b", "p", at(0, 8), "u", 38.1, TemperatureUnit.C, null, null),
            )

        val tile = tile(logs, TrendMetric.TEMPERATURE)

        assertEquals("38,1", tile.headline)
        assertEquals("febbre · max 38,6", tile.detail)
        assertEquals(TileTone.NEGATIVE, tile.tone)
    }

    @Test
    fun `diaper tile compares today with the previous days average`() {
        val logs =
            (1L..6L).flatMap { d ->
                (1..4).map { i -> ActivityLog.Diaper("d$d$i", "p", at(d, 6 + i), "u", DiaperType.WET, null) }
            } +
                ActivityLog.Diaper("t", "p", at(0, 8), "u", DiaperType.WET, null)

        val tile = tile(logs, TrendMetric.DIAPER)

        assertEquals("1", tile.headline)
        assertEquals("▼ −3 vs media", tile.detail)
        assertEquals(TileTone.NEGATIVE, tile.tone)
        assertTrue(tile.bars)
    }
}
