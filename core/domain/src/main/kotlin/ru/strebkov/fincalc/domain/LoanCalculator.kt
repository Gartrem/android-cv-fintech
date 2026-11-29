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

    /**
     * @param extraMonthly ежемесячное досрочное погашение сверх графика; уменьшает срок,
     * размер обязательного платежа не меняется.
     */
    fun calculate(
        amount: BigDecimal,
        annualRatePercent: BigDecimal,
        months: Int,
        type: PaymentType,
        extraMonthly: BigDecimal = BigDecimal.ZERO,
    ): LoanSchedule {
        require(amount > BigDecimal.ZERO) { "Сумма должна быть больше нуля" }
        require(annualRatePercent >= BigDecimal.ZERO) { "Ставка не может быть отрицательной" }
        require(months in 1..MAX_MONTHS) { "Срок от 1 до $MAX_MONTHS месяцев" }
        require(extraMonthly >= BigDecimal.ZERO) { "Досрочный платёж не может быть отрицательным" }

        val monthlyRate = annualRatePercent.divide(PERCENT_TO_MONTHLY, MC)
        val fixed = annuityPayment(amount, monthlyRate, months)
        val basePrincipal = amount.divide(BigDecimal(months), MC).money()
        val payments = buildSchedule(amount, monthlyRate, months, extraMonthly.money()) { interest ->
            when (type) {
                PaymentType.ANNUITY -> fixed - interest
                PaymentType.DIFFERENTIATED -> basePrincipal
            }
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

    /**
     * Общий цикл графика: проценты на остаток, тело долга по правилу [scheduledPrincipal]
     * плюс досрочное погашение. В последнем месяце (или когда остаток меньше платежа)
     * гасится весь остаток.
     */
    private inline fun buildSchedule(
        amount: BigDecimal,
        r: BigDecimal,
        n: Int,
        extra: BigDecimal,
        scheduledPrincipal: (interest: BigDecimal) -> BigDecimal,
    ): List<Payment> {
        val result = ArrayList<Payment>(n)
        var balance = amount.money()
        var month = 1
        while (balance.signum() > 0 && month <= n) {
            val interest = (balance * r).money()
            val principal = if (month == n) balance else (scheduledPrincipal(interest) + extra).min(balance)
            balance = (balance - principal).money()
            result += Payment(month, (principal + interest).money(), principal.money(), interest, balance)
            month++
        }
        return result
    }

    private fun BigDecimal.money(): BigDecimal = setScale(2, RoundingMode.HALF_EVEN)

    companion object {
        const val MAX_MONTHS = 600
        private const val PRECISION = 20
        private const val MONTHS_IN_YEAR = 12
        private const val PERCENT = 100

        /** Годовая ставка в процентах → месячная доля: r / (12 * 100). */
        private val PERCENT_TO_MONTHLY = BigDecimal(MONTHS_IN_YEAR * PERCENT)
        private val MC = MathContext(PRECISION, RoundingMode.HALF_EVEN)
    }
}
