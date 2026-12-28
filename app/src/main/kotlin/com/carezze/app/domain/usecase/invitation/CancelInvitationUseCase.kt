package com.fpculcasi.carezze.domain.usecase.invitation

import com.fpculcasi.carezze.domain.repository.InvitationRepository
import javax.inject.Inject

/** Annulla un invito non ancora usato. */
class CancelInvitationUseCase
    @Inject
    constructor(
        private val invitationRepository: InvitationRepository,
    ) {
        suspend operator fun invoke(code: String): Result<Unit> = invitationRepository.cancelInvitation(code)
    }
