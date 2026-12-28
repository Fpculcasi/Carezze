package com.fpculcasi.carezze.domain.usecase.invitation

import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.repository.InvitationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Segue in tempo reale un singolo invito (es. «Maria ha accettato» sulla schermata di condivisione). */
class ObserveInvitationUseCase
    @Inject
    constructor(
        private val invitationRepository: InvitationRepository,
    ) {
        operator fun invoke(code: String): Flow<Invitation?> = invitationRepository.observeInvitation(code)
    }
