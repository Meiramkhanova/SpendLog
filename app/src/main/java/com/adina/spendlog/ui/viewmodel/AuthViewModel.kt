package com.adina.spendlog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adina.spendlog.data.auth.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthFormState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val user: StateFlow<FirebaseUser?> = authRepository.authState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = authRepository.currentUser
    )

    private val _form = MutableStateFlow(AuthFormState())
    val form: StateFlow<AuthFormState> = _form.asStateFlow()

    private val _isGuest = MutableStateFlow(false)
    val isGuest: StateFlow<Boolean> = _isGuest.asStateFlow()

    fun continueAsGuest() {
        _isGuest.value = true
    }

    fun clearGuest() {
        _isGuest.value = false
    }

    fun onEmailChange(value: String) {
        _form.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _form.update { it.copy(password = value, error = null) }
    }

    fun signIn() = submit { state ->
        authRepository.signIn(state.email, state.password)
    }

    fun signUp() = submit { state ->
        authRepository.signUp(state.email, state.password)
    }

    fun logout() {
        clearGuest()
        authRepository.logout()
    }

    private fun submit(block: suspend (AuthFormState) -> Result<Unit>) {
        val state = _form.value
        if (state.email.isBlank() || state.password.length < 6) {
            _form.update { it.copy(error = "Email and password (min 6) required") }
            return
        }
        _form.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = block(state)
            _form.update {
                it.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.localizedMessage
                )
            }
        }
    }
}