package ru.strebkov.fincalc.ui.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.Scheduler
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.strebkov.fincalc.data.repo.RateRepository
import ru.strebkov.fincalc.di.ComputationScheduler
import ru.strebkov.fincalc.domain.Rate
import ru.strebkov.fincalc.domain.RateFilter
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class RatesUiState(
    val rates: List<Rate> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val query: String = "",
)

/**
 * Данные — Coroutines/Flow (Room + Retrofit), ввод пользователя — RxJava 2:
 * поиск с debounce и distinctUntilChanged, чтобы не фильтровать на каждый символ.
 */
@HiltViewModel
class RatesViewModel @Inject constructor(
    private val repository: RateRepository,
    @ComputationScheduler scheduler: Scheduler,
) : ViewModel() {

    private val loading = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val query = MutableStateFlow("")

    private val queryInput = PublishSubject.create<String>()
    private val disposables = CompositeDisposable()

    val state: StateFlow<RatesUiState> =
        combine(repository.observeRates(), loading, error, query) { rates, l, e, q ->
            RatesUiState(RateFilter.filter(rates, q), l, e, q)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RatesUiState(loading = true))

    init {
        disposables.add(
            queryInput
                .map { it.trim() }
                .debounce(SEARCH_DEBOUNCE_MS, TimeUnit.MILLISECONDS, scheduler)
                .distinctUntilChanged()
                .subscribe { query.value = it },
        )
        refresh()
    }

    fun onQueryChanged(text: String) = queryInput.onNext(text)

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

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}
