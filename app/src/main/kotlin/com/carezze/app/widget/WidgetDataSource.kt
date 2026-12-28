package com.fpculcasi.carezze.widget

import com.fpculcasi.carezze.data.local.db.dao.MedicationLogDao
import com.fpculcasi.carezze.domain.model.Person
import com.fpculcasi.carezze.domain.model.Therapy
import com.fpculcasi.carezze.domain.repository.PersonRepository
import com.fpculcasi.carezze.domain.repository.TherapyRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/** Accesso in sola lettura ai dati necessari ai Widget (Room-first, nessuna dipendenza dalla UI). */
class WidgetDataSource
    @Inject
    constructor(
        private val firebaseAuth: FirebaseAuth,
        private val personRepository: PersonRepository,
        private val therapyRepository: TherapyRepository,
        private val medicationLogDao: MedicationLogDao,
    ) {
        suspend fun persons(): List<Person> {
            val uid = firebaseAuth.currentUser?.uid ?: return emptyList()
            return runCatching {
                withTimeoutOrNull(FETCH_TIMEOUT_MS) { personRepository.observePersons(uid).first() }
            }.getOrNull().orEmpty()
        }

        suspend fun activeTherapies(personId: String): List<Therapy> =
            runCatching {
                withTimeoutOrNull(FETCH_TIMEOUT_MS) {
                    therapyRepository.observeTherapies(personId).first { it.isNotEmpty() }
                }
            }.getOrNull().orEmpty().filter { it.isActive }

        suspend fun nextDose(
            personId: String,
            therapyId: String,
            now: Instant = Instant.now(),
            zone: ZoneId = ZoneId.systemDefault(),
        ): NextDose? {
            val therapy =
                runCatching { therapyRepository.observeTherapies(personId).first() }
                    .getOrNull()
                    ?.firstOrNull { it.id == therapyId }
                    ?: return null
            val confirmed =
                medicationLogDao
                    .getConfirmedLogsForTherapy(
                        therapyId = therapyId,
                        from = now.minus(Duration.ofDays(1)).epochSecond,
                        to = now.plus(Duration.ofDays(2)).epochSecond,
                    ).map { ConfirmedSlot(it.medicationId, it.scheduledTimeEpochSecond) }
            return NextDoseCalculator.compute(therapy, confirmed, now, zone)
        }

        private companion object {
            const val FETCH_TIMEOUT_MS = 5_000L
        }
    }
