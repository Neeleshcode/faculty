package com.facultyms.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.data.repository.AuthRepository
import com.facultyms.data.repository.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AuthUiState(val loading: Boolean = false, val error: String? = null, val role: String? = null)

@HiltViewModel
class AuthViewModel @Inject constructor(
  private val authRepository: AuthRepository,
  private val sessionManager: SessionManager
) : ViewModel() {
  private val _state = MutableStateFlow(AuthUiState())
  val state: StateFlow<AuthUiState> = _state.asStateFlow()

  fun bootstrap() = viewModelScope.launch {
    _state.value = _state.value.copy(role = sessionManager.roleFlow.first())
  }

  fun login(email: String, password: String) = viewModelScope.launch {
    runCatching {
      _state.value = _state.value.copy(loading = true, error = null)
      authRepository.login(email, password)
    }.onSuccess {
      _state.value = AuthUiState(role = it.user.role)
    }.onFailure {
      _state.value = AuthUiState(error = it.message ?: "Login failed")
    }
  }

  fun signup(name: String, email: String, password: String) = viewModelScope.launch {
    runCatching {
      _state.value = _state.value.copy(loading = true, error = null)
      authRepository.signup(name, email, password)
    }.onSuccess { _state.value = AuthUiState(role = it.user.role) }
      .onFailure { _state.value = AuthUiState(error = it.message ?: "Signup failed") }
  }

  fun forgotPassword(email: String) = viewModelScope.launch {
    runCatching { authRepository.forgotPassword(email) }
      .onFailure { _state.value = _state.value.copy(error = it.message ?: "Failed") }
  }

  fun resetPassword(token: String, newPassword: String) = viewModelScope.launch {
    runCatching { authRepository.resetPassword(token, newPassword) }
      .onFailure { _state.value = _state.value.copy(error = it.message ?: "Failed") }
  }

  fun logout() = viewModelScope.launch {
    authRepository.logout()
    _state.value = AuthUiState()
  }
}
