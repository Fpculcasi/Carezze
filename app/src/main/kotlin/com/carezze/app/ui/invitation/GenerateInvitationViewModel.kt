package com.fpculcasi.carezze.ui.invitation

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpculcasi.carezze.data.util.QrCodeGenerator
import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.model.InvitationType
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.invitation.CancelInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.GenerateInvitationUseCase
import com.fpculcasi.carezze.domain.usecase.invitation.ObserveInvitationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface GenerateInvitationUiState {
    data object Loading : GenerateInvitationUiState

    /** Codice in attesa che qualcuno lo usi. */
    data class Success(
        val invitation: Invitation,
        val qrBitmap: Bitmap,
    ) : GenerateInvitationUiState

    /** Aggiornamento live (2B): l'invito è stato accettato — nome/email/data in [invitation]. */
    data class Accepted(
        val invitation: Invitation,
    ) : GenerateInvitationUiState

    data class Error(
        val message: String,
    ) : GenerateInvitationUiState
}

@HiltViewModel
class GenerateInvitationViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val generateInvitationUseCase: GenerateInvitationUseCase,
        private val observeInvitationUseCase: ObserveInvitationUseCase,
        private val cancelInvitationUseCase: CancelInvitationUseCase,
        private val qrCodeGenerator: QrCodeGenerator,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val personId: String = checkNotNull(savedStateHandle["personId"])
        private val personName: String = checkNotNull(savedStateHandle["personName"])

        private val _uiState = MutableStateFlow<GenerateInvitationUiState>(GenerateInvitationUiState.Loading)
        val uiState: StateFlow<GenerateInvitationUiState> = _uiState

        private var observeJob: Job? = null

        init {
            generateInvitation()
        }

        fun generateInvitation() {
            val user =
                authRepository.currentUser ?: run {
                    _uiState.value = GenerateInvitationUiState.Error("Accesso richiesto per condividere")
                    return
                }
            if (!user.canUseInvitations) {
                _uiState.value = GenerateInvitationUiState.Error(ACCOUNT_REQUIRED_MESSAGE)
                return
            }
            observeJob?.cancel()
            _uiState.value = GenerateInvitationUiState.Loading
            viewModelScope.launch {
                generateInvitationUseCase(
                    type = InvitationType.PERSON,
                    targetId = personId,
                    personId = null,
                    userId = user.id,
                    userName = user.displayName,
                    targetName = personName,
                ).fold(
                    onSuccess = { invitation ->
                        val bitmap = qrCodeGenerator.generate(invitation.code)
                        _uiState.value = GenerateInvitationUiState.Success(invitation, bitmap)
                        observe(invitation, bitmap)
                    },
                    onFailure = { e ->
                        _uiState.value = GenerateInvitationUiState.Error(e.message ?: "Errore generazione invito")
                    },
                )
            }
        }

        /** Ascolta l'invito: appena `used` passa a true la schermata mostra chi ha accettato. */
        private fun observe(
            invitation: Invitation,
            bitmap: Bitmap,
        ) {
            observeJob?.cancel()
            observeJob =
                viewModelScope.launch {
                    observeInvitationUseCase(invitation.code)
                        .catch { /* il listener è un di più: se fallisce resta la vista statica */ }
                        .collect { current ->
                            if (current != null && current.used) {
                                _uiState.value = GenerateInvitationUiState.Accepted(current)
                            } else if (current != null) {
                                _uiState.value = GenerateInvitationUiState.Success(current, bitmap)
                            }
                        }
                }
        }

        /** Annulla il codice corrente (solo se non ancora usato) e chiude la schermata. */
        fun cancelInvitation(onDone: () -> Unit) {
            val current = _uiState.value as? GenerateInvitationUiState.Success ?: return
            viewModelScope.launch {
                cancelInvitationUseCase(current.invitation.code).fold(
                    onSuccess = { onDone() },
                    onFailure = { e ->
                        _uiState.value = GenerateInvitationUiState.Error(e.message ?: "Impossibile annullare l'invito")
                    },
                )
            }
        }
    }
