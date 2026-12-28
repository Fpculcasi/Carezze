package com.fpculcasi.carezze.ui.invitation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.invitation.GetInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.RedeemInvitationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RedeemInvitationUiState {
    data object Idle : RedeemInvitationUiState

    data object Loading : RedeemInvitationUiState

    /** Anteprima (D-19): l'invito è valido ma NON ancora consumato. */
    data class Preview(
        val invitation: Invitation,
        val userName: String,
        val userEmail: String,
    ) : RedeemInvitationUiState

    data class Success(
        val invitation: Invitation,
    ) : RedeemInvitationUiState

    data class Error(
        val message: String,
    ) : RedeemInvitationUiState
}

internal fun redeemErrorMessage(e: Throwable): String {
    val m = e.message.orEmpty()
    return when {
        m.contains("already used") -> "Codice già utilizzato"
        m.contains("expired") -> "Codice scaduto: chiedi di generarne uno nuovo"
        m.contains("No invitation") -> "Codice non trovato (o annullato)"
        m.contains("own invitation") -> "Non puoi accettare un invito creato da te"
        m.contains("PERMISSION_DENIED") || m.contains("permission", ignoreCase = true) ->
            "Impossibile accettare l'invito. Il codice potrebbe essere già stato usato o annullato."
        else -> m.ifBlank { "Errore sconosciuto" }
    }
}

@HiltViewModel
class RedeemInvitationViewModel
    @Inject
    constructor(
        private val getInvitationUseCase: GetInvitationUseCase,
        private val redeemInvitationUseCase: RedeemInvitationUseCase,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<RedeemInvitationUiState>(RedeemInvitationUiState.Idle)
        val uiState: StateFlow<RedeemInvitationUiState> = _uiState

        /** Passo 1: legge l'invito e mostra l'anteprima senza consumarlo. */
        fun lookup(code: String) {
            val user =
                authRepository.currentUser ?: run {
                    _uiState.value = RedeemInvitationUiState.Error("Accesso richiesto per riscattare un invito")
                    return
                }
            val email = user.email
            if (email.isNullOrBlank()) {
                _uiState.value =
                    RedeemInvitationUiState.Error(
                        "Per accettare un invito serve un account con email: accedi o registrati.",
                    )
                return
            }
            if (code.length != 8) {
                _uiState.value = RedeemInvitationUiState.Error("Il codice deve essere di 8 caratteri")
                return
            }
            _uiState.value = RedeemInvitationUiState.Loading
            viewModelScope.launch {
                getInvitationUseCase(code.uppercase().trim()).fold(
                    onSuccess = { invitation ->
                        _uiState.value =
                            RedeemInvitationUiState.Preview(
                                invitation = invitation,
                                userName = user.displayName.ifBlank { email },
                                userEmail = email,
                            )
                    },
                    onFailure = { _uiState.value = RedeemInvitationUiState.Error(redeemErrorMessage(it)) },
                )
            }
        }

        /** Passo 2: l'utente conferma → il codice viene consumato (transaction). */
        fun confirm() {
            val preview = _uiState.value as? RedeemInvitationUiState.Preview ?: return
            val user = authRepository.currentUser ?: return
            _uiState.value = RedeemInvitationUiState.Loading
            viewModelScope.launch {
                redeemInvitationUseCase(
                    code = preview.invitation.code,
                    userId = user.id,
                    userName = preview.userName,
                    userEmail = preview.userEmail,
                ).fold(
                    onSuccess = { _uiState.value = RedeemInvitationUiState.Success(it) },
                    onFailure = { _uiState.value = RedeemInvitationUiState.Error(redeemErrorMessage(it)) },
                )
            }
        }

        /** «Rifiuta»/«Indietro»: nessun effetto sul codice, che resta valido. */
        fun reset() {
            _uiState.value = RedeemInvitationUiState.Idle
        }
    }
