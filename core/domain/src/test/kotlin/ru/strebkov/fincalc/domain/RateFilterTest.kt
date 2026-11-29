package ru.strebkov.fincalc.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RateFilterTest {

    private val rates = listOf(
        Rate("USD", "Доллар США", 1, 80.0, 81.0),
        Rate("EUR", "Евро", 1, 90.0, 89.0),
        Rate("CNY", "Китайский юань", 1, 11.0, 11.0),
    )

    @Test
    fun `empty query returns all`() = assertEquals(3, RateFilter.filter(rates, "  ").size)

    @Test
    fun `matches code case-insensitively`() =
        assertEquals(listOf("USD"), RateFilter.filter(rates, "usd").map { it.code })

    @Test
    fun `matches name substring`() =
        assertEquals(listOf("CNY"), RateFilter.filter(rates, "юань").map { it.code })
}
