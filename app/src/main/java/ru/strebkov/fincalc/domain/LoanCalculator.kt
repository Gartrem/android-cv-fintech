package ru.strebkov.fincalc.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class PaymentType { ANNUITY, DIFFERENTIATED }

data class Payment(
    val month: Int,
    val total: BigDecimal,
    val principal: BigDecimal,
    val interest: BigDecimal,
    val balance: BigDecimal,
)

data class LoanSchedule(
    val payments: List<Payment>,
    val totalPaid: BigDecimal,
    val overpayment: BigDecimal,
)

/**
 * Расчёт графика платежей по кредиту.
 * Деньги — BigDecimal с округлением до копеек (HALF_EVEN); последний платёж
 * гасит остаток, чтобы долг стал ровно нулём.
 */
class LoanCalculator {

    fun calculate(amount: BigDecimal, annualRatePercent: BigDecimal, months: Int, type: PaymentType): LoanSchedule {
        require(amount > BigDecimal.ZERO) { "Сумма должна быть больше нуля" }
        require(annualRatePercent >= BigDecimal.ZERO) { "Ставка не может быть отрицательной" }
        require(months in 1..600) { "Срок от 1 до 600 месяцев" }

        val monthlyRate = annualRatePercent.divide(BigDecimal(1200), MC)
        val payments = when (type) {
            PaymentType.ANNUITY -> annuity(amount, monthlyRate, months)
            PaymentType.DIFFERENTIATED -> differentiated(amount, monthlyRate, months)
        }
        val totalPaid = payments.fold(BigDecimal.ZERO) { acc, p -> acc + p.total }.money()
        return LoanSchedule(payments, totalPaid, (totalPaid - amount).money())
    }

    fun annuityPayment(amount: BigDecimal, monthlyRate: BigDecimal, months: Int): BigDecimal {
        if (monthlyRate.signum() == 0) return amount.divide(BigDecimal(months), MC).money()
        // P = S * r / (1 - (1 + r)^-n)
        val factor = BigDecimal.ONE.divide((BigDecimal.ONE + monthlyRate).pow(months, MC), MC)
        return (amount * monthlyRate).divide(BigDecimal.ONE - factor, MC).money()
    }

    private fun annuity(amount: BigDecimal, r: BigDecimal, n: Int): List<Payment> {
        val fixed = annuityPayment(amount, r, n)
        var balance = amount.money()
        return (1..n).map { month ->
            val interest = (balance * r).money()
            val principal = if (month == n) balance else (fixed - interest).min(balance)
            balance = (balance - principal).money()
            Payment(month, (principal + interest).money(), principal.money(), interest, balance)
        }
    }

    private fun differentiated(amount: BigDecimal, r: BigDecimal, n: Int): List<Payment> {
        val basePrincipal = amount.divide(BigDecimal(n), MC).money()
        var balance = amount.money()
        return (1..n).map { month ->
            val interest = (balance * r).money()
            val principal = if (month == n) balance else basePrincipal
            balance = (balance - principal).money()
            Payment(month, (principal + interest).money(), principal.money(), interest, balance)
        }
    }

    private fun BigDecimal.money(): BigDecimal = setScale(2, RoundingMode.HALF_EVEN)

    private companion object {
        val MC = MathContext(20, RoundingMode.HALF_EVEN)
    }
}
