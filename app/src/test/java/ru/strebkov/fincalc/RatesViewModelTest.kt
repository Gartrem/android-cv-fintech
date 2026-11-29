package ru.strebkov.fincalc

import io.reactivex.schedulers.TestScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import ru.strebkov.fincalc.data.repo.RateRepository
import ru.strebkov.fincalc.domain.Rate
import ru.strebkov.fincalc.ui.rates.RatesViewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalCoroutinesApi::class)
class RatesViewModelTest {

    private class FakeRepo(var fail: Boolean = false) : RateRepository {
        val rates = MutableStateFlow(
            listOf(
                Rate("USD", "Доллар США", 1, 80.0, 81.0),
                Rate("EUR", "Евро", 1, 90.0, 89.0),
            ),
        )
        override fun observeRates() = rates
        override suspend fun refresh(): Result<Unit> =
            if (fail) Result.failure(RuntimeException("offline")) else Result.success(Unit)
    }

    private val scheduler = TestScheduler()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `search is applied only after debounce`() = runTest {
        val vm = RatesViewModel(FakeRepo(), scheduler)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        vm.onQueryChanged("u")
        vm.onQueryChanged("us")
        vm.onQueryChanged("usd")
        scheduler.advanceTimeBy(RatesViewModel.SEARCH_DEBOUNCE_MS - 1, TimeUnit.MILLISECONDS)
        assertEquals(2, vm.state.value.rates.size)

        scheduler.advanceTimeBy(1, TimeUnit.MILLISECONDS)
        assertEquals(listOf("USD"), vm.state.value.rates.map { it.code })
        assertEquals("usd", vm.state.value.query)
    }

    @Test
    fun `refresh failure shows error but keeps cached rates`() = runTest {
        val vm = RatesViewModel(FakeRepo(fail = true), scheduler)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        assertNotNull(vm.state.value.error)
        assertEquals(2, vm.state.value.rates.size)
        assertEquals(false, vm.state.value.loading)
    }
}
