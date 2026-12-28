package com.fpculcasi.carezze.domain.usecase.invitation

import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.model.InvitationStatus
import com.fpculcasi.carezze.domain.model.InvitationType
import com.fpculcasi.carezze.domain.repository.InvitationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class InvitationLifecycleUseCasesTest {
    private val repository = mockk<InvitationRepository>()

    @Test
    fun `GetInvitation returns preview without redeeming`() =
        runTest {
            val inv = invitation()
            coEvery { repository.getInvitation("AB12CD34") } returns Result.success(inv)

            val result = GetInvitationUseCase(repository)("AB12CD34")

            assertEquals(inv, result.getOrNull())
            coVerify(exactly = 0) { repository.redeemInvitation(any(), any(), any(), any()) }
        }

    @Test
    fun `GetInvitation propagates failure for used or expired code`() =
        runTest {
            coEvery { repository.getInvitation("AB12CD34") } returns
                Result.failure(IllegalStateException("Invitation already used"))

            assertTrue(GetInvitationUseCase(repository)("AB12CD34").isFailure)
        }

    @Test
    fun `ObserveInvitation emits live updates and null when cancelled`() =
        runTest {
            val accepted = invitation(used = true)
            every { repository.observeInvitation("AB12CD34") } returns flowOf(invitation(), accepted, null)

            val emitted = ObserveInvitationUseCase(repository)("AB12CD34").toList()

            assertEquals(listOf(invitation(), accepted, null), emitted)
        }

    @Test
    fun `CancelInvitation delegates to repository`() =
        runTest {
            coEvery { repository.cancelInvitation("AB12CD34") } returns Result.success(Unit)

            val result = CancelInvitationUseCase(repository)("AB12CD34")

            assertTrue(result.isSuccess)
            coVerify(exactly = 1) { repository.cancelInvitation("AB12CD34") }
        }

    @Test
    fun `status is derived from used flag and expiry`() {
        val now = Instant.parse("2026-12-28T10:00:00Z")
        assertEquals(InvitationStatus.PENDING, invitation(expiresAt = now.plusSeconds(60)).status(now))
        assertEquals(InvitationStatus.EXPIRED, invitation(expiresAt = now.minusSeconds(60)).status(now))
        assertEquals(
            InvitationStatus.ACCEPTED,
            invitation(used = true, expiresAt = now.minusSeconds(60)).status(now),
        )
    }

    private fun invitation(
        used: Boolean = false,
        expiresAt: Instant = Instant.parse("2026-12-29T10:00:00Z"),
    ) = Invitation(
        id = "AB12CD34",
        type = InvitationType.PERSON,
        targetId = "pid-1",
        personId = null,
        targetName = "Vittoria",
        createdBy = "uid-1",
        createdByName = "Francesco",
        code = "AB12CD34",
        expiresAt = expiresAt,
        used = used,
        usedBy = if (used) "uid-2" else null,
        usedAt = if (used) Instant.parse("2026-12-28T09:00:00Z") else null,
        usedByName = if (used) "Maria Rossi" else null,
        usedByEmail = if (used) "maria@email.it" else null,
    )
}
