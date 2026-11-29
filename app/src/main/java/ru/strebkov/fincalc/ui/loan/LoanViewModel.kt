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

sealed interface LoanState {
    data object Idle : LoanState
    data class Result(val schedule: LoanSchedule, val amount: BigDecimal) : LoanState
    data class Error(val message: String) : LoanState
}

@HiltViewModel
class LoanViewModel @Inject constructor(
    private val calculator: LoanCalculator,
) : ViewModel() {

    private val _state = MutableLiveData<LoanState>(LoanState.Idle)
    val state: LiveData<LoanState> = _state

    fun calculate(amountText: String, rateText: String, monthsText: String, type: PaymentType) {
        val amount = amountText.replace(" ", "").replace(',', '.').toBigDecimalOrNull()
        val rate = rateText.replace(',', '.').toBigDecimalOrNull()
        val months = monthsText.trim().toIntOrNull()
        if (amount == null || rate == null || months == null) {
            _state.value = LoanState.Error("Заполните все поля числами")
            return
        }
        _state.value = runCatching { calculator.calculate(amount, rate, months, type) }
            .fold(
                onSuccess = { LoanState.Result(it, amount) },
                onFailure = { LoanState.Error(it.message ?: "Ошибка расчёта") },
            )
    }
}
