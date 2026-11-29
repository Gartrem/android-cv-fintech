package ru.strebkov.fincalc.ui.loan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ru.strebkov.fincalc.domain.LoanCalculator
import ru.strebkov.fincalc.domain.LoanSchedule
import ru.strebkov.fincalc.domain.PaymentType
import java.math.BigDecimal
import javax.inject.Inject

data class LoanInput(
    val amount: String,
    val rate: String,
    val months: String,
    val extra: String,
    val type: PaymentType,
)

sealed interface LoanState {
    data object Idle : LoanState

    data class Result(
        val amount: BigDecimal,
        val base: LoanSchedule,
        /** График с досрочным погашением; null, если досрочки нет. */
        val early: LoanSchedule?,
    ) : LoanState {
        val shown: LoanSchedule get() = early ?: base
        val monthsSaved: Int get() = early?.let { base.payments.size - it.payments.size } ?: 0
        val interestSaved: BigDecimal get() = early?.let { base.overpayment - it.overpayment } ?: BigDecimal.ZERO
    }

    data class Error(val message: String) : LoanState
}

@HiltViewModel
class LoanViewModel @Inject constructor(
    private val calculator: LoanCalculator,
) : ViewModel() {

    private val _state = MutableLiveData<LoanState>(LoanState.Idle)
    val state: LiveData<LoanState> = _state

    fun calculate(input: LoanInput) {
        val amount = input.amount.toMoney()
        val rate = input.rate.toMoney()
        val months = input.months.trim().toIntOrNull()
        val extra = if (input.extra.isBlank()) BigDecimal.ZERO else input.extra.toMoney()
        if (amount == null || rate == null || months == null || extra == null) {
            _state.value = LoanState.Error("Заполните поля числами")
            return
        }
        _state.value = runCatching {
            val base = calculator.calculate(amount, rate, months, input.type)
            val early = if (extra.signum() > 0) calculator.calculate(amount, rate, months, input.type, extra) else null
            LoanState.Result(amount, base, early)
        }.getOrElse { LoanState.Error(it.message ?: "Ошибка расчёта") }
    }

    private fun String.toMoney(): BigDecimal? =
        replace(" ", "").replace(' '.toString(), "").replace(',', '.').toBigDecimalOrNull()
}
