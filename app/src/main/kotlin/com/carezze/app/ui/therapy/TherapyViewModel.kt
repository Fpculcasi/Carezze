package com.fpculcasi.carezze.ui.therapy

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpculcasi.carezze.domain.model.Medication
import com.fpculcasi.carezze.domain.model.MedicationLog
import com.fpculcasi.carezze.domain.model.MedicationStatus
import com.fpculcasi.carezze.domain.model.Therapy
import com.fpculcasi.carezze.domain.model.TherapyDuration
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.therapy.AddManualMedicationLogUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.CreateTherapyUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.DeleteTherapyUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.GetTherapyUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.ObserveLogsUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.ObserveTherapiesUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.ScheduleCalculator
import com.fpculcasi.carezze.domain.usecase.therapy.TerminateTherapyUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.UpdateTherapyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

data class MedicationFormState(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val dosage: String = "1",
    val dosageUnit: String = "pillola",
    val frequencyHours: Int = 24,
)

data class AddTherapyFormState(
    val step: Int = 1,
    val therapyName: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val isFixed: Boolean = false,
    val fixedDays: String = "7",
    val medications: List<MedicationFormState> = listOf(MedicationFormState()),
)

@HiltViewModel
class TherapyViewModel
    @Inject
    constructor(
        private val observeTherapies: ObserveTherapiesUseCase,
        private val observeLogs: ObserveLogsUseCase,
        private val createTherapy: CreateTherapyUseCase,
        private val deleteTherapyUseCase: DeleteTherapyUseCase,
        private val terminateTherapyUseCase: TerminateTherapyUseCase,
        private val getTherapyUseCase: GetTherapyUseCase,
        private val updateTherapyUseCase: UpdateTherapyUseCase,
        private val addManualMedicationLogUseCase: AddManualMedicationLogUseCase,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val userId: String? get() = authRepository.currentUser?.id

        private val therapiesCache = mutableMapOf<String, StateFlow<List<Therapy>>>()
        private val logsCache = mutableMapOf<String, StateFlow<List<MedicationLog>>>()

        fun therapiesFor(personId: String): StateFlow<List<Therapy>> =
            therapiesCache.getOrPut(personId) {
                observeTherapies(personId)
                    .catch { e ->
                        Log.e("TherapyViewModel", "therapiesFor($personId) error", e)
                        emit(emptyList())
                    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
            }

        fun logsFor(
            personId: String,
            therapyId: String,
        ): StateFlow<List<MedicationLog>> =
            logsCache.getOrPut("$personId/$therapyId") {
                observeLogs(personId, therapyId)
                    .catch { e ->
                        Log.e("TherapyViewModel", "logsFor($personId/$therapyId) error", e)
                        emit(emptyList())
                    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
            }

        fun progressFor(
            therapy: Therapy,
            logs: List<MedicationLog>,
        ): Float {
            val fixed = therapy.duration as? TherapyDuration.Fixed ?: return -1f
            val totalDoses =
                therapy.medications.sumOf { med ->
                    val dosesPerDay = if (med.frequencyHours > 0) 24 / med.frequencyHours else 1
                    dosesPerDay * fixed.days
                }
            if (totalDoses == 0) return 0f
            val taken = logs.count { it.status == MedicationStatus.TAKEN }
            return (taken.toFloat() / totalDoses).coerceIn(0f, 1f)
        }

        fun remainingDoses(
            therapy: Therapy,
            logs: List<MedicationLog>,
        ): Int {
            val fixed = therapy.duration as? TherapyDuration.Fixed ?: return -1
            val totalDoses =
                therapy.medications.sumOf { med ->
                    val dosesPerDay = if (med.frequencyHours > 0) 24 / med.frequencyHours else 1
                    dosesPerDay * fixed.days
                }
            val completed = logs.count { it.status == MedicationStatus.TAKEN || it.status == MedicationStatus.SKIPPED }
            return (totalDoses - completed).coerceAtLeast(0)
        }

        private val _form = MutableStateFlow(AddTherapyFormState())
        val form: StateFlow<AddTherapyFormState> = _form.asStateFlow()

        fun resetForm() {
            _form.value = AddTherapyFormState()
        }

        fun updateTherapyName(name: String) = _form.update { it.copy(therapyName = name) }

        fun updateStartDate(date: LocalDate) = _form.update { it.copy(startDate = date) }

        fun updateIsFixed(fixed: Boolean) = _form.update { it.copy(isFixed = fixed) }

        fun updateFixedDays(days: String) = _form.update { it.copy(fixedDays = days) }

        fun addMedication() = _form.update { it.copy(medications = it.medications + MedicationFormState()) }

        fun removeMedication(id: String) =
            _form.update {
                it.copy(
                    medications = it.medications.filter { m -> m.id != id },
                )
            }

        fun updateMedication(updated: MedicationFormState) =
            _form.update {
                it.copy(medications = it.medications.map { m -> if (m.id == updated.id) updated else m })
            }

        fun nextStep() = _form.update { it.copy(step = it.step + 1) }

        fun prevStep() = _form.update { it.copy(step = it.step - 1) }

        fun submitTherapy(
            personId: String,
            onDone: () -> Unit,
        ) {
            val uid = userId ?: return
            val state = _form.value
            val duration =
                if (state.isFixed) {
                    TherapyDuration.Fixed(state.fixedDays.toIntOrNull() ?: 7)
                } else {
                    TherapyDuration.Indefinite
                }
            val medications =
                state.medications.mapNotNull { m ->
                    if (m.name.isBlank()) return@mapNotNull null
                    val dosage = m.dosage.toDoubleOrNull() ?: 1.0
                    Medication(
                        id = m.id,
                        name = m.name,
                        dosage = dosage,
                        dosageUnit = m.dosageUnit,
                        frequencyHours = m.frequencyHours,
                        scheduledTimes = ScheduleCalculator.computeScheduledTimes(m.frequencyHours),
                        startDate = state.startDate,
                        notes = null,
                    )
                }
            viewModelScope.launch {
                createTherapy(
                    personId = personId,
                    name = state.therapyName,
                    startDate = state.startDate,
                    duration = duration,
                    medications = medications,
                    userId = uid,
                )
                resetForm()
            }
            onDone()
        }

        fun deleteTherapy(
            personId: String,
            therapyId: String,
        ) {
            viewModelScope.launch { deleteTherapyUseCase(personId, therapyId) }
        }

        fun terminateTherapy(
            personId: String,
            therapyId: String,
        ) {
            viewModelScope.launch { terminateTherapyUseCase(personId, therapyId) }
        }

        private var editingTherapy: Therapy? = null

        fun loadTherapyForEdit(
            personId: String,
            therapyId: String,
        ) {
            viewModelScope.launch {
                val therapy = getTherapyUseCase(personId, therapyId).getOrNull() ?: return@launch
                editingTherapy = therapy
                _form.value =
                    AddTherapyFormState(
                        step = 1,
                        therapyName = therapy.name,
                        startDate = therapy.startDate,
                        isFixed = therapy.duration is TherapyDuration.Fixed,
                        fixedDays = (therapy.duration as? TherapyDuration.Fixed)?.days?.toString() ?: "7",
                        medications =
                            therapy.medications
                                .map { med ->
                                    MedicationFormState(
                                        id = med.id,
                                        name = med.name,
                                        dosage = med.dosage.toString(),
                                        dosageUnit = med.dosageUnit,
                                        frequencyHours = med.frequencyHours,
                                    )
                                }.ifEmpty { listOf(MedicationFormState()) },
                    )
            }
        }

        fun addManualLog(
            personId: String,
            therapyId: String,
            medicationId: String,
            takenAt: Instant,
        ) {
            val uid = userId ?: return
            viewModelScope.launch {
                addManualMedicationLogUseCase(personId, therapyId, medicationId, takenAt, uid)
            }
        }

        fun submitEditTherapy(onDone: () -> Unit) {
            val base = editingTherapy ?: return
            val state = _form.value
            val duration =
                if (state.isFixed) {
                    TherapyDuration.Fixed(state.fixedDays.toIntOrNull() ?: 7)
                } else {
                    TherapyDuration.Indefinite
                }
            val medications =
                state.medications.mapNotNull { m ->
                    if (m.name.isBlank()) return@mapNotNull null
                    Medication(
                        id = m.id,
                        name = m.name,
                        dosage = m.dosage.toDoubleOrNull() ?: 1.0,
                        dosageUnit = m.dosageUnit,
                        frequencyHours = m.frequencyHours,
                        scheduledTimes = ScheduleCalculator.computeScheduledTimes(m.frequencyHours),
                        startDate = state.startDate,
                        notes = null,
                    )
                }
            viewModelScope.launch {
                updateTherapyUseCase(
                    base.copy(
                        name = state.therapyName,
                        startDate = state.startDate,
                        duration = duration,
                        medications = medications,
                    ),
                )
                editingTherapy = null
                resetForm()
                onDone()
            }
        }
    }
