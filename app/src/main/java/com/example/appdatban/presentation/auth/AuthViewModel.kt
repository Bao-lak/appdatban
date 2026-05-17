package com.example.appdatban.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.local.UserSession
import com.example.appdatban.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class SessionState {
    data object Loading : SessionState()
    data object Unauthenticated : SessionState()
    data class Authenticated(val session: UserSession) : SessionState()
}

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val authenticated: Boolean = false,
    val isAdmin: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val sessionState: StateFlow<SessionState> = repository.sessionFlow
        .map<UserSession?, SessionState> { s ->
            if (s == null) SessionState.Unauthenticated else SessionState.Authenticated(s)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(error = "Vui lòng nhập email và mật khẩu")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val resp = repository.login(email.trim(), password)
            _uiState.value = AuthUiState(
                authenticated = resp.success,
                isAdmin = resp.role.equals("admin", ignoreCase = true),
                error = if (!resp.success) resp.message ?: "Đăng nhập thất bại" else null
            )
        }
    }

    fun register(fullName: String, email: String, phone: String?, password: String) {
        if (fullName.isBlank() || email.isBlank() || password.length < 6) {
            _uiState.value = AuthUiState(error = "Họ tên, email và mật khẩu (>=6 ký tự) không được trống")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val resp = repository.register(fullName.trim(), email.trim(), phone?.trim(), password)
            _uiState.value = AuthUiState(
                authenticated = resp.success,
                isAdmin = resp.role.equals("admin", ignoreCase = true),
                error = if (!resp.success) resp.message ?: "Đăng ký thất bại" else null
            )
        }
    }

    fun logout() {
        _uiState.value = AuthUiState()
        viewModelScope.launch { repository.logout() }
    }

    fun consumeError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
