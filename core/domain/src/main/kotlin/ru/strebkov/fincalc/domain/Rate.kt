package ru.strebkov.fincalc.domain

data class Rate(
    val code: String,
    val name: String,
    val nominal: Int,
    val value: Double,
    val previous: Double,
) {
    val change: Double get() = value - previous
}
