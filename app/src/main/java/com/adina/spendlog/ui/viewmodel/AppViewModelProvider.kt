package com.adina.spendlog.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adina.spendlog.SpendLogApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val container = spendLogApplication().container
            SpendLogViewModel(
                repository = container.financeRepository,
                authRepository = container.authRepository
            )
        }
        initializer {
            val container = spendLogApplication().container
            TransactionFormViewModel(
                savedStateHandle = createSavedStateHandle(),
                repository = container.financeRepository,
                authRepository = container.authRepository
            )
        }
        initializer {
            RatesViewModel(spendLogApplication().container.ratesRepository)
        }
        initializer {
            AuthViewModel(spendLogApplication().container.authRepository)
        }
    }
}

private fun CreationExtras.spendLogApplication(): SpendLogApplication =
    this[APPLICATION_KEY] as SpendLogApplication
