package com.fpculcasi.carezze.widget

import com.fpculcasi.carezze.domain.model.Therapy
import com.fpculcasi.carezze.domain.model.TherapyDuration
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/** Prossima dose da mostrare nel Widget Terapia. */
data class NextDose(
    val medicationId: String,
    val medicationName: String,
    val dosage: Double,
    val dosageUnit: String,
    val scheduledAt: Instant,
    val isOverdue: Boolean,
) {
    /** Minuti mancanti (positivo) o trascorsi (negativo → [isOverdue]) rispetto a [now]. */
    fun minutesFrom(now: Instant): Long = Duration.between(now, scheduledAt).toMinutes()
}

/** Dose già confermata (TAKEN/SKIPPED) per un Orario Schedulato. */
data class ConfirmedSlot(
    val medicationId: String,
    val scheduledEpochSecond: Long,
)

object NextDoseCalculator {
    const val OVERDUE_GRACE_MINUTES = 120L
    const val MATCH_TOLERANCE_SECONDS = 60L

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    /**
     * Prima dose non confermata tra oggi (incluse quelle in ritardo entro [OVERDUE_GRACE_MINUTES]) e domani.
     * Restituisce null se la Terapia non è attiva o non ha Orari Schedulati futuri.
     */
    fun compute(
        therapy: Therapy,
        confirmed: List<ConfirmedSlot>,
        now: Instant,
        zone: ZoneId,
    ): NextDose? {
        if (!therapy.isActive) return null
        val today = now.atZone(zone).toLocalDate()
        val lastDate = lastTherapyDate(therapy)
        val earliestAllowed = now.minus(Duration.ofMinutes(OVERDUE_GRACE_MINUTES))

        return therapy.medications
            .flatMap { med ->
                listOf(today, today.plusDays(1))
                    .filter { date -> !date.isBefore(med.startDate) && (lastDate == null || !date.isAfter(lastDate)) }
                    .flatMap { date ->
                        med.scheduledTimes
                            .mapNotNull { runCatching { LocalTime.parse(it, timeFormatter) }.getOrNull() }
                            .map { time -> date.atTime(time).atZone(zone).toInstant() }
                            .filter { slot -> !slot.isBefore(earliestAllowed) }
                            .filterNot { slot -> confirmed.any { it.matches(med.id, slot) } }
                            .map { slot ->
                                NextDose(
                                    medicationId = med.id,
                                    medicationName = med.name,
                                    dosage = med.dosage,
                                    dosageUnit = med.dosageUnit,
                                    scheduledAt = slot,
                                    isOverdue = slot.isBefore(now),
                                )
                            }
                    }
            }.minByOrNull { it.scheduledAt }
    }

    private fun ConfirmedSlot.matches(
        medId: String,
        slot: Instant,
    ): Boolean = medicationId == medId && abs(scheduledEpochSecond - slot.epochSecond) <= MATCH_TOLERANCE_SECONDS

    private fun lastTherapyDate(therapy: Therapy): LocalDate? =
        when (val duration = therapy.duration) {
            is TherapyDuration.Fixed -> therapy.startDate.plusDays(duration.days.toLong() - 1)
            TherapyDuration.Indefinite -> null
        }
}
