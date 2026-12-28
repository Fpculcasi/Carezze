package com.fpculcasi.carezze.domain.model

import java.time.Instant

data class Invitation(
    val id: String,
    val type: InvitationType,
    val targetId: String,
    val personId: String?,
    val targetName: String,
    val createdBy: String,
    val createdByName: String,
    val code: String,
    val expiresAt: Instant,
    val used: Boolean,
    val usedBy: String?,
    val usedAt: Instant?,
    val usedByName: String? = null,
    val usedByEmail: String? = null,
) {
    /** Stato derivato per la UI del creatore (D-19). */
    fun status(now: Instant = Instant.now()): InvitationStatus =
        when {
            used -> InvitationStatus.ACCEPTED
            now.isAfter(expiresAt) -> InvitationStatus.EXPIRED
            else -> InvitationStatus.PENDING
        }
}

enum class InvitationStatus { PENDING, ACCEPTED, EXPIRED }

enum class InvitationType { PERSON, THERAPY }
