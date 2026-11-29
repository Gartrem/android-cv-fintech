package ru.strebkov.fincalc

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ru.strebkov.fincalc.domain.LoanCalculator
import ru.strebkov.fincalc.domain.PaymentType
import ru.strebkov.fincalc.ui.loan.LoanInput
import ru.strebkov.fincalc.ui.loan.LoanState
import ru.strebkov.fincalc.ui.loan.LoanViewModel

class LoanViewModelTest {

    @get:Rule
    val instantLiveData = InstantTaskExecutorRule()

    private val vm = LoanViewModel(LoanCalculator())

    private fun input(amount: String = "1 000 000", rate: String = "18", months: String = "36", extra: String = "") =
        LoanInput(amount, rate, months, extra, PaymentType.ANNUITY)

    @Test
    fun `initial state is idle`() = assertEquals(LoanState.Idle, vm.state.value)

    @Test
    fun `valid input produces result without early schedule`() {
        vm.calculate(input())
        val s = vm.state.value as LoanState.Result
        assertEquals(36, s.base.payments.size)
        assertNull(s.early)
        assertEquals(0, s.monthsSaved)
    }

    @Test
    fun `extra payment produces savings`() {
        vm.calculate(input(extra = "20000"))
        val s = vm.state.value as LoanState.Result
        assertTrue(s.monthsSaved > 0)
        assertTrue(s.interestSaved.signum() > 0)
    }

    @Test
    fun `comma decimal separator is accepted`() {
        vm.calculate(input(rate = "17,5"))
        assertTrue(vm.state.value is LoanState.Result)
    }

    @Test
    fun `non-numeric input shows error`() {
        vm.calculate(input(amount = "abc"))
        assertTrue(vm.state.value is LoanState.Error)
    }

    @Test
    fun `domain validation error is surfaced`() {
        vm.calculate(input(months = "0"))
        assertEquals("Срок от 1 до 600 месяцев", (vm.state.value as LoanState.Error).message)
    }
}
