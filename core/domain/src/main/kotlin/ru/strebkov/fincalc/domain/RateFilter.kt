package ru.strebkov.fincalc.domain

/** Фильтрация списка курсов по коду или названию валюты, без учёта регистра. */
object RateFilter {
    fun filter(rates: List<Rate>, query: String): List<Rate> {
        val q = query.trim()
        if (q.isEmpty()) return rates
        return rates.filter { it.code.contains(q, ignoreCase = true) || it.name.contains(q, ignoreCase = true) }
    }
}
