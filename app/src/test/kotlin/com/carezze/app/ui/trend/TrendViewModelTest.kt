package com.fpculcasi.carezze.ui.trend

import androidx.lifecycle.SavedStateHandle
import com.fpculcasi.carezze.domain.model.ActivityLog
import com.fpculcasi.carezze.domain.model.Language
import com.fpculcasi.carezze.domain.model.Person
import com.fpculcasi.carezze.domain.model.TemperatureUnit
import com.fpculcasi.carezze.domain.model.User
import com.fpculcasi.carezze.domain.model.WeightUnit
import com.fpculcasi.carezze.domain.repository.AuthRepository
import com.fpculcasi.carezze.domain.usecase.activity.ObserveActivityLogsUseCase
import com.fpculcasi.carezze.domain.usecase.person.GetPersonUseCase
import com.fpculcasi.carezze.domain.usecase.stats.ChartPeriod
import com.fpculcasi.carezze.domain.usecase.therapy.ObserveLogsUseCase
import com.fpculcasi.carezze.domain.usecase.therapy.ObserveTherapiesUseCase
import com.fpculcasi.carezze.domain.usecase.user.ObserveUserUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TrendViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val observeActivityLogs = mockk<ObserveActivityLogsUseCase>()
    private val observeTherapies = mockk<ObserveTherapiesUseCase>()
    private val observeLogs = mockk<ObserveLogsUseCase>()
    private val observeUser = mockk<ObserveUserUseCase>()
    private val getPerson = mockk<GetPersonUseCase>()
    private val authRepository = mockk<AuthRepository>()

    private val user =
        User("uid-1", null, "T", Language.IT, TemperatureUnit.C, "22:00", "08:00", emptyList(), emptyList(), false)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(dispatcher)
        every { authRepository.currentUser } returns user
        every { observeUser("uid-1") } returns flowOf(user)
        coEvery { getPerson("p1") } returns Result.success(Person("p1", "Vittoria", "Vicky", "uid-1", emptyMap()))
        every { observeTherapies("p1") } returns flowOf(emptyList())
        every { observeActivityLogs("p1", any(), any()) } returns
            flowOf(listOf(ActivityLog.Weight("w", "p1", Instant.now(), "u", 6.8, WeightUnit.KG, null, null, null)))
    }

    @AfterEach
    fun teardown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(metric: String? = null) =
        TrendViewModel(
            observeActivityLogs,
            observeTherapies,
            observeLogs,
            observeUser,
            getPerson,
            authRepository,
            SavedStateHandle(listOfNotNull("personId" to "p1", metric?.let { "metric" to it }).toMap()),
        )

    @Test
    fun `starts on weight with the person's nickname and the default period`() =
        runTest(dispatcher) {
            val vm = viewModel()
            val job = launch { vm.uiState.collect {} }

            val state = vm.uiState.value!!
            assertEquals(TrendMetric.WEIGHT, state.metric)
            assertEquals(ChartPeriod.QUARTER, state.period)
            assertEquals("Peso · Vicky", state.content?.kind)
            assertEquals("6,8", state.content?.headline)
            job.cancel()
        }

    @Test
    fun `route metric selects the initial tab and periods are remembered per metric`() =
        runTest(dispatcher) {
            val vm = viewModel(metric = "TEMPERATURE")
            val job = launch { vm.uiState.collect {} }
            assertEquals(TrendMetric.TEMPERATURE, vm.uiState.value!!.metric)

            vm.selectPeriod(ChartPeriod.MONTH)
            assertEquals(ChartPeriod.MONTH, vm.uiState.value!!.period)

            vm.selectMetric(TrendMetric.WEIGHT)
            assertEquals(ChartPeriod.QUARTER, vm.uiState.value!!.period)

            vm.selectMetric(TrendMetric.TEMPERATURE)
            assertEquals(ChartPeriod.MONTH, vm.uiState.value!!.period)
            job.cancel()
        }
}
