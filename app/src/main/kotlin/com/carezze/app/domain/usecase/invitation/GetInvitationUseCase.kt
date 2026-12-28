package com.fpculcasi.carezze.domain.usecase.invitation

import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.repository.InvitationRepository
import javax.inject.Inject

/** Anteprima di un invito per chi lo riceve: non lo consuma. */
class GetInvitationUseCase
    @Inject
    constructor(
        private val invitationRepository: InvitationRepository,
    ) {
        suspend operator fun invoke(code: String): Result<Invitation> = invitationRepository.getInvitation(code)
    }
