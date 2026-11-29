package ru.strebkov.fincalc.ui.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.strebkov.fincalc.data.repo.RateRepository
import ru.strebkov.fincalc.domain.Rate
import javax.inject.Inject

data class RatesUiState(
    val rates: List<Rate> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class RatesViewModel @Inject constructor(
    private val repository: RateRepository,
) : ViewModel() {

    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val state: StateFlow<RatesUiState> =
        combine(repository.observeRates(), loading, error) { rates, l, e -> RatesUiState(rates, l, e) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RatesUiState(loading = true))

    init {
        refresh()
    }

    fun refresh() {
        if (loading.value) return
        viewModelScope.launch {
            loading.value = true
            error.value = null
            repository.refresh().onFailure {
                error.value = "Нет связи с сервером — показаны сохранённые курсы"
            }
            loading.value = false
        }
    }
}
