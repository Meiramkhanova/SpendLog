package com.adina.spendlog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adina.spendlog.data.repository.Rate
import com.adina.spendlog.data.repository.RatesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RatesUiState {
    object Loading : RatesUiState
    data class Success(val rates: List<Rate>) : RatesUiState
    data class Error(val message: String) : RatesUiState
}

class RatesViewModel(private val repository: RatesRepository) : ViewModel() {

    private val _state = MutableStateFlow<RatesUiState>(RatesUiState.Loading)
    val state: StateFlow<RatesUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        _state.value = RatesUiState.Loading
        viewModelScope.launch {
            repository.getRates()
                .onSuccess { rates -> _state.value = RatesUiState.Success(rates) }
                .onFailure { e -> _state.value = RatesUiState.Error(e.message ?: "Could not load rates") }
        }
    }
}