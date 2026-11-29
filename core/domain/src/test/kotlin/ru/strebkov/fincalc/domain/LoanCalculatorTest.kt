package ru.strebkov.fincalc.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class LoanCalculatorTest {

    private val calc = LoanCalculator()

    @Test
    fun `annuity payment matches reference formula`() {
        // 1 000 000 ₽, 12% годовых, 12 мес → 88 848.79 ₽
        val p = calc.annuityPayment(BigDecimal("1000000"), BigDecimal("0.01"), 12)
        assertEquals(BigDecimal("88848.79"), p)
    }

    @Test
    fun `annuity schedule closes debt to exactly zero`() {
        val s = calc.calculate(BigDecimal("1000000"), BigDecimal("18"), 36, PaymentType.ANNUITY)
        assertEquals(36, s.payments.size)
        assertEquals(BigDecimal("0.00"), s.payments.last().balance)
        val principalSum = s.payments.fold(BigDecimal.ZERO) { a, p -> a + p.principal }
        assertEquals(BigDecimal("1000000.00"), principalSum)
    }

    @Test
    fun `differentiated payments decrease and overpay less than annuity`() {
        val amount = BigDecimal("500000")
        val diff = calc.calculate(amount, BigDecimal("15"), 24, PaymentType.DIFFERENTIATED)
        val ann = calc.calculate(amount, BigDecimal("15"), 24, PaymentType.ANNUITY)
        diff.payments.zipWithNext().forEach { (a, b) -> assertTrue(a.total > b.total) }
        assertTrue(diff.overpayment < ann.overpayment)
        assertEquals(BigDecimal("0.00"), diff.payments.last().balance)
    }

    @Test
    fun `zero rate splits amount evenly without overpayment`() {
        val s = calc.calculate(BigDecimal("1200"), BigDecimal.ZERO, 12, PaymentType.ANNUITY)
        assertTrue(s.payments.all { it.total == BigDecimal("100.00") })
        assertEquals(BigDecimal("0.00"), s.overpayment)
    }

    @Test
    fun `early repayment shortens term and reduces overpayment`() {
        val amount = BigDecimal("1000000")
        val base = calc.calculate(amount, BigDecimal("18"), 36, PaymentType.ANNUITY)
        val early = calc.calculate(amount, BigDecimal("18"), 36, PaymentType.ANNUITY, BigDecimal("20000"))
        assertTrue(early.payments.size < base.payments.size)
        assertTrue(early.overpayment < base.overpayment)
        assertEquals(BigDecimal("0.00"), early.payments.last().balance)
        val principalSum = early.payments.fold(BigDecimal.ZERO) { a, p -> a + p.principal }
        assertEquals(BigDecimal("1000000.00"), principalSum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects non-positive amount`() {
        calc.calculate(BigDecimal.ZERO, BigDecimal("10"), 12, PaymentType.ANNUITY)
    }
}
