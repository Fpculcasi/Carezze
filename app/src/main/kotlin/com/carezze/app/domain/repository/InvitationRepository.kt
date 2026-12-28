package com.fpculcasi.carezze.domain.repository

import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.model.InvitationType
import kotlinx.coroutines.flow.Flow

interface InvitationRepository {
    /** Inviti creati da [userId] (storico per la schermata Membri). */
    fun observeInvitations(userId: String): Flow<List<Invitation>>

    /** Singolo invito per [code] (il codice è l'id del documento); emette `null` se annullato/inesistente. */
    fun observeInvitation(code: String): Flow<Invitation?>

    suspend fun generateInvitation(
        type: InvitationType,
        targetId: String,
        personId: String?,
        userId: String,
        userName: String,
        targetName: String,
    ): Result<Invitation>

    /** Anteprima per chi riceve il codice: NON consuma l'invito. Fallisce se inesistente, usato o scaduto. */
    suspend fun getInvitation(code: String): Result<Invitation>

    suspend fun redeemInvitation(
        code: String,
        userId: String,
        userName: String,
        userEmail: String,
    ): Result<Invitation>

    /** Annulla un invito non ancora usato (solo il creatore, vedi rules). */
    suspend fun cancelInvitation(code: String): Result<Unit>

    suspend fun revokeAccess(
        targetId: String,
        type: InvitationType,
        memberUserId: String,
        personId: String? = null,
    ): Result<Unit>
}
