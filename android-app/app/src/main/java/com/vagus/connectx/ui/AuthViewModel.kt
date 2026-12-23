package com.vagus.connectx.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vagus.connectx.data.repository.AuthRepository
import com.vagus.connectx.data.model.AuthUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.login(email, password)
                _uiState.value = AuthUiState(
                    isSuccess = response.success,
                    message = response.message ?: "Login completed"
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    message = e.message ?: "Login failed. Please try again."
                )
            }
        }
    }
    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.register(name, email, password)
                _uiState.value = AuthUiState(
                    isSuccess = response.success,
                    message = response.message ?: "Registration completed"
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    message = e.message ?: "Registration failed. Please try again."
                )
            }
        }
    }
    fun resetState() {
        _uiState.value = AuthUiState()
    }
}
