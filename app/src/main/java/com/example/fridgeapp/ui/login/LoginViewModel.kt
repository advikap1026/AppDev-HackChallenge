package com.example.fridgeapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridgeapp.data.ServiceLocator
import com.example.fridgeapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val creatingAccount: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null
) {
    val canSubmit: Boolean get() = username.isNotBlank() && password.isNotBlank() && !loading
}

class LoginViewModel(
    private val users: UserRepository = ServiceLocator.userRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) { _uiState.value = _uiState.value.copy(username = value, error = null) }
    fun onPasswordChange(value: String) { _uiState.value = _uiState.value.copy(password = value, error = null) }
    fun toggleMode() { _uiState.value = _uiState.value.copy(creatingAccount = !_uiState.value.creatingAccount, error = null) }

    fun submit(onLoggedIn: () -> Unit) {
        val state = _uiState.value
        if (!state.canSubmit) return
        _uiState.value = state.copy(loading = true, error = null)
        viewModelScope.launch {
            val error = if (state.creatingAccount) users.register(state.username, state.password)
            else users.logIn(state.username, state.password)
            _uiState.value = _uiState.value.copy(loading = false, error = error)
            if (error == null) {
                _uiState.value = LoginUiState()
                onLoggedIn()
            }
        }
    }
}
