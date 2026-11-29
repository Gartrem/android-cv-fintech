package ru.strebkov.fincalc

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.strebkov.fincalc.data.remote.CbrApi

/** Проверяет контракт Retrofit-интерфейса с реальным HTTP через MockWebServer. */
class CbrApiTest {

    private val server = MockWebServer()
    private lateinit var api: CbrApi

    @Before
    fun setUp() {
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CbrApi::class.java)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `parses CBR daily json`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """
                {"Date":"2026-11-30T11:30:00+03:00",
                 "Valute":{
                   "USD":{"ID":"R01235","NumCode":"840","CharCode":"USD","Nominal":1,"Name":"Доллар США","Value":80.5,"Previous":81.0},
                   "JPY":{"ID":"R01820","NumCode":"392","CharCode":"JPY","Nominal":100,"Name":"Японских иен","Value":52.1,"Previous":52.3}
                 }}
                """.trimIndent(),
            ),
        )

        val response = api.daily()

        assertEquals("/daily_json.js", server.takeRequest().path)
        assertEquals(2, response.valute.size)
        assertEquals(100, response.valute.getValue("JPY").nominal)
        assertEquals(80.5, response.valute.getValue("USD").value, 1e-9)
    }

    @Test(expected = HttpException::class)
    fun `server error is propagated as HttpException`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        api.daily()
    }
}
