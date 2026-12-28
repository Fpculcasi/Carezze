package com.fpculcasi.carezze.ui.invitation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.model.InvitationStatus
import com.fpculcasi.carezze.domain.model.InvitationType
import com.fpculcasi.carezze.domain.model.MemberRole
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.invitation.CancelInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.ObserveInvitationsUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.RevokeAccessUseCase
import com.fpculcasi.carezze.domain.usecase.person.ObservePersonsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class MemberItem(
    val userId: String,
    val role: MemberRole,
    val displayName: String? = null,
    val email: String? = null,
    /** Quando il membro ha accettato l'invito (`null` per il proprietario o se l'invito non è tracciato). */
    val acceptedAt: Instant? = null,
)

/** Riga della sezione «Inviti» (storico del creatore, 1A). */
data class InviteItem(
    val code: String,
    val status: InvitationStatus,
    val expiresAt: Instant,
    val acceptedByName: String? = null,
    val acceptedByEmail: String? = null,
    val acceptedAt: Instant? = null,
)

data class MembersUiState(
    val personName: String = "",
    val members: List<MemberItem> = emptyList(),
    val invites: List<InviteItem> = emptyList(),
    val currentUserId: String = "",
    val isOwner: Boolean = false,
    val canUseInvitations: Boolean = true,
    val isRevoking: Boolean = false,
    val error: String? = null,
)

/** Arricchisce i membri con nome/email/data presi dall'invito accettato (puro, testato). */
internal fun buildMemberItems(
    members: Map<String, MemberRole>,
    invitations: List<Invitation>,
    currentUserId: String,
    currentUserName: String?,
): List<MemberItem> {
    val acceptedByUser =
        invitations
            .filter { it.used && it.usedBy != null }
            .groupBy { it.usedBy!! }
            .mapValues { (_, list) -> list.maxByOrNull { it.usedAt ?: Instant.EPOCH }!! }
    return members
        .map { (uid, role) ->
            val inv = acceptedByUser[uid]
            MemberItem(
                userId = uid,
                role = role,
                displayName = if (uid == currentUserId) currentUserName else inv?.usedByName,
                email = inv?.usedByEmail,
                acceptedAt = if (role == MemberRole.OWNER) null else inv?.usedAt,
            )
        }.sortedWith(compareBy({ it.role != MemberRole.OWNER }, { it.acceptedAt ?: Instant.EPOCH }))
}

/** Inviti della Persona: in attesa per primi, poi accettati/scaduti dal più recente (puro, testato). */
internal fun buildInviteItems(
    invitations: List<Invitation>,
    personId: String,
    now: Instant = Instant.now(),
): List<InviteItem> =
    invitations
        .filter { it.type == InvitationType.PERSON && it.targetId == personId }
        .map { inv ->
            InviteItem(
                code = inv.code,
                status = inv.status(now),
                expiresAt = inv.expiresAt,
                acceptedByName = inv.usedByName,
                acceptedByEmail = inv.usedByEmail,
                acceptedAt = inv.usedAt,
            )
        }.sortedWith(
            compareBy<InviteItem> { it.status != InvitationStatus.PENDING }
                .thenByDescending { it.acceptedAt ?: it.expiresAt },
        )

@HiltViewModel
class MembersViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        observePersonsUseCase: ObservePersonsUseCase,
        observeInvitationsUseCase: ObserveInvitationsUseCase,
        private val revokeAccessUseCase: RevokeAccessUseCase,
        private val cancelInvitationUseCase: CancelInvitationUseCase,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val personId: String = checkNotNull(savedStateHandle["personId"])
        private val currentUser = authRepository.currentUser
        private val currentUserId = currentUser?.id ?: ""

        val uiState: StateFlow<MembersUiState> =
            combine(
                observePersonsUseCase(currentUserId),
                // gli inviti sono un di più: se il listener fallisce i membri si vedono comunque
                observeInvitationsUseCase(currentUserId).catch { emit(emptyList()) },
            ) { persons, invitations ->
                val person = persons.firstOrNull { it.id == personId }
                MembersUiState(
                    personName = person?.name ?: "",
                    members =
                        buildMemberItems(
                            members = person?.members ?: emptyMap(),
                            invitations = invitations.filter { it.targetId == personId },
                            currentUserId = currentUserId,
                            currentUserName = currentUser?.displayName,
                        ),
                    invites = buildInviteItems(invitations, personId),
                    currentUserId = currentUserId,
                    isOwner = person?.members?.get(currentUserId) == MemberRole.OWNER,
                    canUseInvitations = currentUser?.canUseInvitations == true,
                )
            }.catch { emit(MembersUiState(error = it.message)) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MembersUiState())

        fun revokeAccess(memberUserId: String) {
            viewModelScope.launch {
                revokeAccessUseCase(
                    targetId = personId,
                    type = InvitationType.PERSON,
                    memberUserId = memberUserId,
                )
            }
        }

        fun cancelInvitation(code: String) {
            viewModelScope.launch { cancelInvitationUseCase(code) }
        }
    }
