package ru.strebkov.fincalc

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.strebkov.fincalc.data.local.RateDao
import ru.strebkov.fincalc.data.local.RateEntity
import ru.strebkov.fincalc.data.remote.CbrApi
import ru.strebkov.fincalc.data.remote.DailyResponse
import ru.strebkov.fincalc.data.remote.ValuteDto
import ru.strebkov.fincalc.data.repo.RateRepositoryImpl
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RateRepositoryTest {

    private class FakeDao : RateDao {
        val store = MutableStateFlow<List<RateEntity>>(emptyList())
        override fun observeAll() = store
        override suspend fun insertAll(items: List<RateEntity>) { store.value = store.value + items }
        override suspend fun clear() { store.value = emptyList() }
    }

    private class FakeApi(var fail: Boolean = false) : CbrApi {
        override suspend fun daily(): DailyResponse {
            if (fail) throw IOException("offline")
            return DailyResponse(
                "2026-11-30",
                mapOf("USD" to ValuteDto("USD", 1, "Доллар США", 80.5, 81.0)),
            )
        }
    }

    @Test
    fun `refresh saves network data to cache`() = runTest {
        val dao = FakeDao()
        val repo = RateRepositoryImpl(FakeApi(), dao, StandardTestDispatcher(testScheduler))

        assertTrue(repo.refresh().isSuccess)
        val rates = repo.observeRates().first()
        assertEquals("USD", rates.single().code)
        assertEquals(-0.5, rates.single().change, 1e-9)
    }

    @Test
    fun `network failure keeps cached data`() = runTest {
        val dao = FakeDao()
        val api = FakeApi()
        val repo = RateRepositoryImpl(api, dao, StandardTestDispatcher(testScheduler))
        repo.refresh()

        api.fail = true
        assertTrue(repo.refresh().isFailure)
        assertEquals(1, repo.observeRates().first().size)
    }
}
