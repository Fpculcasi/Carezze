package com.fpculcasi.carezze.domain.usecase.invitation

import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.repository.InvitationRepository
import javax.inject.Inject

class RedeemInvitationUseCase
    @Inject
    constructor(
        private val invitationRepository: InvitationRepository,
    ) {
        /** [userName]/[userEmail] vengono scritti sull'invito: il creatore vede chi ha accettato. */
        suspend operator fun invoke(
            code: String,
            userId: String,
            userName: String,
            userEmail: String,
        ): Result<Invitation> = invitationRepository.redeemInvitation(code, userId, userName, userEmail)
    }
