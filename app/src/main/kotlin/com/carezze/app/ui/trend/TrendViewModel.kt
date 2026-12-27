package com.fpculcasi.carezze.ui.trend

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.activity.ObserveActivityLogsUseCase
import com.fpculcasi.carezze.domain.usecase.person.GetPersonUseCase
import com.fpculcasi.carezze.domain.usecase.stats.ChartPeriod
import com.fpculcasi.carezze.domain.usecase.therapy.ObserveLogsUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.ObserveTherapiesUseCase
import com.fpculcasi.carezze.domain.usecase.user.ObserveUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class TrendUiState(
    val metric: TrendMetric,
    val period: ChartPeriod,
    val content: TrendContent?,
)

private data class Selection(
    val metric: TrendMetric,
    val period: ChartPeriod,
)

@HiltViewModel
class TrendViewModel
    @Inject
    constructor(
        private val observeActivityLogs: ObserveActivityLogsUseCase,
        private val observeTherapies: ObserveTherapiesUseCase,
        private val observeLogs: ObserveLogsUseCase,
        private val observeUser: ObserveUserUseCase,
        private val getPerson: GetPersonUseCase,
        private val authRepository: AuthRepository,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        val personId: String = checkNotNull(savedStateHandle["personId"])

        private val metric = MutableStateFlow(TrendMetric.parse(savedStateHandle["metric"]) ?: TrendMetric.WEIGHT)
        private val chosenPeriods = MutableStateFlow<Map<TrendMetric, ChartPeriod>>(emptyMap())

        private val selection: Flow<Selection> =
            combine(metric, chosenPeriods) { m, periods -> Selection(m, periods[m] ?: m.defaultPeriod) }

        private val personName: Flow<String> =
            flow { emit(getPerson(personId).getOrNull()?.let { it.nickname ?: it.name }.orEmpty()) }

        private val temperatureUnit: Flow<TemperatureUnit> =
            (authRepository.currentUser?.id?.let { observeUser(it) } ?: flowOf(null))
                .map { it?.temperatureUnit ?: TemperatureUnit.C }
                .catch { emit(TemperatureUnit.C) }

        private val activityLogs: Flow<List<ActivityLog>> =
            selection
                .map { it.period }
                .distinctUntilChanged()
                .flatMapLatest { period ->
                    val zone = ZoneId.systemDefault()
                    val from =
                        period
                            .startDate(
                                Instant.now().atZone(zone).toLocalDate(),
                            )?.atStartOfDay(zone)
                            ?.toInstant()
                    observeActivityLogs(personId, from ?: Instant.EPOCH, Instant.now().plus(1, ChronoUnit.DAYS))
                }.catch { e ->
                    Log.e("TrendViewModel", "activityLogs($personId) error", e)
                    emit(emptyList())
                }

        private val doses: Flow<List<DoseEntry>> =
            metric
                .map { it == TrendMetric.THERAPY }
                .distinctUntilChanged()
                .flatMapLatest { needed -> if (needed) doseEntries() else flowOf(emptyList()) }

        val uiState: StateFlow<TrendUiState?> =
            combine(selection, activityLogs, doses, temperatureUnit, personName) { sel, logs, doseList, unit, name ->
                val input = TrendInput(name, logs, doseList, unit)
                TrendUiState(
                    sel.metric,
                    sel.period,
                    TrendBuilder.build(sel.metric, sel.period, input, Instant.now(), ZoneId.systemDefault()),
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

        fun selectMetric(value: TrendMetric) {
            metric.value = value
        }

        fun selectPeriod(value: ChartPeriod) {
            chosenPeriods.update { it + (metric.value to value) }
        }

        private fun doseEntries(): Flow<List<DoseEntry>> =
            observeTherapies(personId)
                .flatMapLatest { therapies ->
                    if (therapies.isEmpty()) {
                        flowOf(emptyList())
                    } else {
                        combine(
                            therapies.map { therapy ->
                                observeLogs(personId, therapy.id).catch { emit(emptyList()) }.map { logs ->
                                    logs.mapNotNull { log ->
                                        therapy.medications
                                            .find { it.id == log.medicationId }
                                            ?.let { DoseEntry(log, therapy.name, it.name) }
                                    }
                                }
                            },
                        ) { lists -> lists.flatMap { it } }
                    }
                }.catch { e ->
                    Log.e("TrendViewModel", "doses($personId) error", e)
                    emit(emptyList())
                }

        private companion object {
            const val STOP_TIMEOUT_MS = 5_000L
        }
    }
