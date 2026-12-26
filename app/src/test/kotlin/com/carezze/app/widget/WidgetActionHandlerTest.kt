package com.fpculcasi.carezze.widget

import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.DiaperType
import com.fpculcasi.carezze.domain.model.MealType
import com.fpculcasi.carezze.domain.model.MedicationLog
import com.fpculcasi.carezze.domain.model.MedicationStatus
import com.fpculcasi.carezze.domain.repository.ActivityLogRepository
import com.fpculcasi.carezze.domain.repository.MedicationLogRepository
import com.fpculcasi.carezze.domain.usecase.activity.LogActivityUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.LogMedicationUseCase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class WidgetActionHandlerTest {
    private val activityRepo = mockk<ActivityLogRepository>()
    private val medicationRepo = mockk<MedicationLogRepository>()
    private val auth = mockk<FirebaseAuth>()
    private val handler =
        WidgetActionHandler(LogActivityUseCase(activityRepo), LogMedicationUseCase(medicationRepo), auth)
    private val now = Instant.parse("2026-03-10T10:00:00Z")

    private fun signedIn(uid: String? = "u1") {
        every { auth.currentUser } returns
            uid?.let { id -> mockk<FirebaseUser> { every { this@mockk.uid } returns id } }
    }

    private fun captureActivity() =
        slot<ActivityLog>().also { captured ->
            coEvery { activityRepo.logActivity("p1", capture(captured)) } answers { Result.success(captured.captured) }
        }

    @Test
    fun `logDiaper writes a Diaper log for the person with the chosen type`() =
        runTest {
            signedIn()
            val captured = captureActivity()

            val result = handler.logDiaper("p1", DiaperType.BOTH, now)

            assertTrue(result.isSuccess)
            val log = captured.captured as ActivityLog.Diaper
            assertEquals(DiaperType.BOTH, log.diaperType)
            assertEquals("p1", log.personId)
            assertEquals("u1", log.loggedBy)
            assertEquals(now, log.timestamp)
        }

    @Test
    fun `logMeal writes a Meal log with the chosen type and no amount`() =
        runTest {
            signedIn()
            val captured = captureActivity()

            val result = handler.logMeal("p1", MealType.FORMULA, now)

            assertTrue(result.isSuccess)
            val log = captured.captured as ActivityLog.Meal
            assertEquals(MealType.FORMULA, log.mealType)
            assertEquals(null, log.amount)
            assertEquals("u1", log.loggedBy)
        }

    @Test
    fun `markTaken logs a TAKEN medication for the scheduled slot`() =
        runTest {
            signedIn()
            coEvery {
                medicationRepo.logMedication("p1", "t1", "m1", now, MedicationStatus.TAKEN, "u1", any())
            } returns Result.success(mockk<MedicationLog>())

            val result = handler.markTaken("p1", "t1", "m1", now)

            assertTrue(result.isSuccess)
            coVerify(exactly = 1) {
                medicationRepo.logMedication("p1", "t1", "m1", now, MedicationStatus.TAKEN, "u1", any())
            }
        }

    @Test
    fun `actions fail without writing when no user is signed in`() =
        runTest {
            signedIn(null)

            assertTrue(handler.logDiaper("p1", DiaperType.WET, now).isFailure)
            assertTrue(handler.logMeal("p1", MealType.BREAST, now).isFailure)
            assertTrue(handler.markTaken("p1", "t1", "m1", now).isFailure)
            coVerify(exactly = 0) { activityRepo.logActivity(any(), any()) }
            coVerify(exactly = 0) { medicationRepo.logMedication(any(), any(), any(), any(), any(), any(), any()) }
        }

    @Test
    fun `repository failure is propagated as failure`() =
        runTest {
            signedIn()
            coEvery { activityRepo.logActivity(any(), any()) } returns Result.failure(Exception("boom"))

            assertTrue(handler.logDiaper("p1", DiaperType.WET, now).isFailure)
        }
}
