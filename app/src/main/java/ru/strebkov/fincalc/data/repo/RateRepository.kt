package ru.strebkov.fincalc.data.repo

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import ru.strebkov.fincalc.data.local.RateDao
import ru.strebkov.fincalc.data.local.RateEntity
import ru.strebkov.fincalc.data.remote.CbrApi
import ru.strebkov.fincalc.di.IoDispatcher
import ru.strebkov.fincalc.domain.Rate
import javax.inject.Inject
import javax.inject.Singleton

interface RateRepository {
    /** Offline-first: UI всегда читает из Room, сеть только обновляет кэш. */
    fun observeRates(): Flow<List<Rate>>
    suspend fun refresh(): Result<Unit>
}

@Singleton
class RateRepositoryImpl @Inject constructor(
    private val api: CbrApi,
    private val dao: RateDao,
    @IoDispatcher private val io: CoroutineDispatcher,
) : RateRepository {

    override fun observeRates(): Flow<List<Rate>> = dao.observeAll().map { list ->
        list.map { Rate(it.code, it.name, it.nominal, it.value, it.previous) }
    }

    override suspend fun refresh(): Result<Unit> = withContext(io) {
        runCatching {
            val now = System.currentTimeMillis()
            val items = api.daily().valute.values.map {
                RateEntity(it.charCode, it.name, it.nominal, it.value, it.previous, now)
            }
            dao.replaceAll(items)
        }
    }
}
