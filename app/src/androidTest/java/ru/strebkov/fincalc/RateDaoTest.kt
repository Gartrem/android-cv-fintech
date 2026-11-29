package ru.strebkov.fincalc

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.strebkov.fincalc.data.local.RateDao
import ru.strebkov.fincalc.data.local.RateDatabase
import ru.strebkov.fincalc.data.local.RateEntity

@RunWith(AndroidJUnit4::class)
class RateDaoTest {

    private lateinit var db: RateDatabase
    private lateinit var dao: RateDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), RateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.rateDao()
    }

    @After
    fun tearDown() = db.close()

    private fun rate(code: String) = RateEntity(code, code, 1, 1.0, 1.0, 0L)

    @Test
    fun replaceAll_removesStaleRows_andSortsByCode() = runTest {
        dao.insertAll(listOf(rate("USD"), rate("GBP")))
        dao.replaceAll(listOf(rate("USD"), rate("EUR")))

        assertEquals(listOf("EUR", "USD"), dao.observeAll().first().map { it.code })
    }
}
