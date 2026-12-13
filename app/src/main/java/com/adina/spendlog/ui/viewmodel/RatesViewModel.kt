package com.adina.spendlog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adina.spendlog.data.repository.Rate
import com.adina.spendlog.data.repository.RatesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RatesUiState(
    val rates: List<Rate> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class RatesViewModel(private val repository: RatesRepository) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val state: StateFlow<RatesUiState> = combine(
        repository.rates,
        isRefreshing,
        error
    ) { rates, refreshing, err ->
        RatesUiState(
            rates = rates,
            isLoading = refreshing && rates.isEmpty(),
            error = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RatesUiState()
    )

    init {
        refresh()
    }

    fun retry() = refresh()

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            error.value = null
            repository.refresh()
                .onFailure { e ->
                    // если кэш пуст — покажем ошибку; если есть кэш — оставим данные
                    if (state.value.rates.isEmpty()) {
                        error.value = e.message ?: "Could not load rates"
                    }
                }
            isRefreshing.value = false
        }
    }
}