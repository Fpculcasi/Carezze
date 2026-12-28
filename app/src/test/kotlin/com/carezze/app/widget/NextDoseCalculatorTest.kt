package com.fpculcasi.carezze.widget

import com.fpculcasi.carezze.domain.model.Medication
import com.fpculcasi.carezze.domain.model.Therapy
import com.fpculcasi.carezze.domain.model.TherapyDuration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class NextDoseCalculatorTest {
    private val zone = ZoneId.of("Europe/Rome")
    private val day = LocalDate.of(2026, 3, 10)

    private fun at(
        hour: Int,
        minute: Int = 0,
        date: LocalDate = day,
    ) = LocalDateTime.of(date, java.time.LocalTime.of(hour, minute)).atZone(zone).toInstant()

    private fun med(
        id: String = "m1",
        times: List<String>,
        start: LocalDate = day.minusDays(1),
    ) = Medication(id, "Tachipirina", 250.0, "mg", 8, times, start, null)

    private fun therapy(
        vararg meds: Medication,
        active: Boolean = true,
        duration: TherapyDuration = TherapyDuration.Indefinite,
    ) = Therapy(
        id = "t1",
        personId = "p1",
        name = "Febbre",
        createdBy = "u1",
        startDate = day.minusDays(1),
        duration = duration,
        isActive = active,
        members = emptyMap(),
        medications = meds.toList(),
    )

    @Test
    fun `picks the earliest upcoming slot today`() {
        val result =
            NextDoseCalculator.compute(
                therapy(med(times = listOf("08:00", "16:00", "00:00"))),
                emptyList(),
                at(10, 30),
                zone,
            )
        assertEquals(at(16), result?.scheduledAt)
        assertFalse(result!!.isOverdue)
        assertEquals(330, result.minutesFrom(at(10, 30)))
    }

    @Test
    fun `unconfirmed past slot within grace is overdue`() {
        val result =
            NextDoseCalculator.compute(
                therapy(med(times = listOf("08:00", "16:00"))),
                emptyList(),
                at(9),
                zone,
            )
        assertEquals(at(8), result?.scheduledAt)
        assertTrue(result!!.isOverdue)
        assertEquals(-60, result.minutesFrom(at(9)))
    }

    @Test
    fun `confirmed past slot is skipped`() {
        val confirmed = listOf(ConfirmedSlot("m1", at(8).epochSecond))
        val result =
            NextDoseCalculator.compute(therapy(med(times = listOf("08:00", "16:00"))), confirmed, at(9), zone)
        assertEquals(at(16), result?.scheduledAt)
    }

    @Test
    fun `slot older than grace is ignored`() {
        val result = NextDoseCalculator.compute(therapy(med(times = listOf("08:00"))), emptyList(), at(11), zone)
        assertEquals(at(8, date = day.plusDays(1)), result?.scheduledAt)
    }

    @Test
    fun `after last slot rolls over to tomorrow`() {
        val confirmed = listOf(ConfirmedSlot("m1", at(20).epochSecond))
        val result = NextDoseCalculator.compute(therapy(med(times = listOf("20:00"))), confirmed, at(21), zone)
        assertEquals(at(20, date = day.plusDays(1)), result?.scheduledAt)
    }

    @Test
    fun `confirmation of another medication does not hide the slot`() {
        val confirmed = listOf(ConfirmedSlot("other", at(16).epochSecond))
        val result = NextDoseCalculator.compute(therapy(med(times = listOf("16:00"))), confirmed, at(10), zone)
        assertEquals(at(16), result?.scheduledAt)
    }

    @Test
    fun `confirmation within tolerance matches the slot`() {
        val confirmed = listOf(ConfirmedSlot("m1", at(16).epochSecond + 45))
        val result = NextDoseCalculator.compute(therapy(med(times = listOf("16:00"))), confirmed, at(10), zone)
        assertEquals(at(16, date = day.plusDays(1)), result?.scheduledAt)
    }

    @Test
    fun `earliest slot across several medications wins`() {
        val t =
            therapy(
                med(id = "a", times = listOf("18:00")),
                med(id = "b", times = listOf("14:00")),
            )
        val result = NextDoseCalculator.compute(t, emptyList(), at(10), zone)
        assertEquals("b", result?.medicationId)
    }

    @Test
    fun `inactive therapy has no next dose`() {
        val t = therapy(med(times = listOf("16:00")), active = false)
        assertNull(NextDoseCalculator.compute(t, emptyList(), at(10), zone))
    }

    @Test
    fun `fixed therapy past its last day has no next dose`() {
        val t = therapy(med(times = listOf("08:00")), duration = TherapyDuration.Fixed(1))
        assertNull(NextDoseCalculator.compute(t, emptyList(), at(20), zone))
    }

    @Test
    fun `medication starting tomorrow is not proposed today`() {
        val t = therapy(med(times = listOf("16:00"), start = day.plusDays(1)))
        val result = NextDoseCalculator.compute(t, emptyList(), at(10), zone)
        assertEquals(at(16, date = day.plusDays(1)), result?.scheduledAt)
    }

    @Test
    fun `invalid scheduled time is ignored`() {
        val t = therapy(med(times = listOf("nope", "16:00")))
        assertEquals(at(16), NextDoseCalculator.compute(t, emptyList(), at(10), zone)?.scheduledAt)
    }

    @Test
    fun `no scheduled times gives null`() {
        assertNull(NextDoseCalculator.compute(therapy(med(times = emptyList())), emptyList(), at(10), zone))
    }
}
