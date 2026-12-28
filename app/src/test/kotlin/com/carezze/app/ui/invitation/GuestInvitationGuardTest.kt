package com.fpculcasi.carezze.ui.invitation

import androidx.lifecycle.SavedStateHandle
import com.fpculcasi.carezze.data.util.QrCodeGenerator
import com.fpculcasi.carezze.domain.model.Language
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.User
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.invitation.CancelInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.GenerateInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.GetInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.ObserveInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.RedeemInvitationUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** D-21: un ospite (senza email) non può né condividere né accettare inviti. */
class GuestInvitationGuardTest {
    private val guest =
        User(
            id = "guest",
            email = null,
            displayName = "Ospite",
            language = Language.IT,
            temperatureUnit = TemperatureUnit.C,
            quietHoursStart = "22:00",
            quietHoursEnd = "07:00",
            personAccess = emptyList(),
            therapyAccess = emptyList(),
            isAnonymous = true,
        )

    private val authRepository =
        mockk<AuthRepository> {
            every { currentUser } returns guest
        }

    @Test
    fun `guest cannot look up an invitation to accept`() {
        val getUseCase = mockk<GetInvitationUseCase>()
        val viewModel = RedeemInvitationViewModel(getUseCase, mockk<RedeemInvitationUseCase>(), authRepository)

        viewModel.lookup("AB23CD45")

        assertEquals(RedeemInvitationUiState.Error(ACCOUNT_REQUIRED_MESSAGE), viewModel.uiState.value)
        coVerify(exactly = 0) { getUseCase(any()) }
    }

    @Test
    fun `guest cannot generate an invitation`() {
        val generateUseCase = mockk<GenerateInvitationUseCase>()
        val savedStateHandle =
            mockk<SavedStateHandle> {
                every { get<String>("personId") } returns "p1"
                every { get<String>("personName") } returns "Vittoria"
            }

        val viewModel =
            GenerateInvitationViewModel(
                savedStateHandle,
                generateUseCase,
                mockk<ObserveInvitationUseCase>(),
                mockk<CancelInvitationUseCase>(),
                mockk<QrCodeGenerator>(),
                authRepository,
            )

        assertEquals(GenerateInvitationUiState.Error(ACCOUNT_REQUIRED_MESSAGE), viewModel.uiState.value)
        coVerify(exactly = 0) { generateUseCase(any(), any(), any(), any(), any(), any()) }
    }
}
