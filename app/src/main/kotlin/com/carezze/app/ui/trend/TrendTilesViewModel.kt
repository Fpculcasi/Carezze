package com.fpculcasi.carezze.ui.trend

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.activity.ObserveActivityLogsUseCase
import com.fpculcasi.carezze.domain.usecase.user.ObserveUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/** Tile della Dashboard (5.7.14): una serie di 90 giorni per Persona, unità temperatura dal profilo. */
@HiltViewModel
class TrendTilesViewModel
    @Inject
    constructor(
        private val observeActivityLogs: ObserveActivityLogsUseCase,
        private val observeUser: ObserveUserUseCase,
        private val authRepository: AuthRepository,
    ) : ViewModel() {
        private val cache = mutableMapOf<String, StateFlow<List<TrendTile>>>()

        private val temperatureUnit =
            (authRepository.currentUser?.id?.let { observeUser(it) } ?: flowOf(null))
                .map { it?.temperatureUnit ?: TemperatureUnit.C }
                .catch { emit(TemperatureUnit.C) }

        fun tilesFor(personId: String): StateFlow<List<TrendTile>> =
            cache.getOrPut(personId) {
                val now = Instant.now()
                val logs =
                    observeActivityLogs(
                        personId,
                        now.minus(HISTORY_DAYS, ChronoUnit.DAYS),
                        now.plus(1, ChronoUnit.DAYS),
                    )
                combine(logs, temperatureUnit) { activity, unit ->
                    TrendTiles.build(activity, unit, Instant.now(), ZoneId.systemDefault())
                }.catch { e ->
                    Log.e("TrendTilesViewModel", "tiles($personId) error", e)
                    emit(emptyList())
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
            }

        private companion object {
            const val HISTORY_DAYS = 90L
            const val STOP_TIMEOUT_MS = 5_000L
        }
    }
