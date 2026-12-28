package com.fpculcasi.carezze.widget

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.MealType
import com.fpculcasi.carezze.domain.model.MedicationStatus
import com.fpculcasi.carezze.domain.usecase.activity.LogActivityUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.LogMedicationUseCase
import com.google.firebase.auth.FirebaseAuth
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/** Logica delle azioni 1-tap dei Widget: riusa i Use Case esistenti (Room-first, sync in background). */
class WidgetActionHandler
    @Inject
    constructor(
        private val logActivityUseCase: LogActivityUseCase,
        private val logMedicationUseCase: LogMedicationUseCase,
        private val firebaseAuth: FirebaseAuth,
    ) {
        suspend fun logDiaper(
            personId: String,
            type: DiaperType,
            now: Instant = Instant.now(),
        ): Result<Unit> =
            withUser { uid ->
                logActivityUseCase(
                    personId,
                    ActivityLog.Diaper(UUID.randomUUID().toString(), personId, now, uid, type, null),
                ).map { }
            }

        suspend fun logMeal(
            personId: String,
            type: MealType,
            now: Instant = Instant.now(),
        ): Result<Unit> =
            withUser { uid ->
                logActivityUseCase(
                    personId,
                    ActivityLog.Meal(UUID.randomUUID().toString(), personId, now, uid, null, null, type, null),
                ).map { }
            }

        suspend fun markTaken(
            personId: String,
            therapyId: String,
            medicationId: String,
            scheduledTime: Instant,
        ): Result<Unit> =
            withUser { uid ->
                logMedicationUseCase(
                    personId = personId,
                    therapyId = therapyId,
                    medicationId = medicationId,
                    scheduledTime = scheduledTime,
                    status = MedicationStatus.TAKEN,
                    userId = uid,
                ).map { }
            }

        private suspend fun withUser(block: suspend (String) -> Result<Unit>): Result<Unit> {
            val uid =
                firebaseAuth.currentUser?.uid
                    ?: return Result.failure(IllegalStateException("No signed-in user"))
            return block(uid)
        }
    }
