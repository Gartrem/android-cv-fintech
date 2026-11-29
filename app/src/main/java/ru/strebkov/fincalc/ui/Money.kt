package ru.strebkov.fincalc.ui

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Money {
    private val format = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("ru", "RU")))

    fun format(value: BigDecimal): String = format.format(value) + " ₽"
    fun format(value: Double): String = format.format(value)
}
