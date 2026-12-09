package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.launch

data class AuthUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun updateUsername(value: String) {
        uiState = uiState.copy(username = value, errorMessage = null)
    }

    fun updateEmail(value: String) {
        uiState = uiState.copy(email = value, errorMessage = null)
    }

    fun updatePassword(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun login(onSuccess: () -> Unit) {
        val email = uiState.email.trim()
        val password = uiState.password

        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repositoryAuth.login(email, password).fold(
                onSuccess = {
                    uiState = uiState.copy(isLoading = false)
                    onSuccess()
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Login gagal"
                    )
                }
            )
        }
    }

    fun register(onSuccess: () -> Unit) {
        val username = uiState.username.trim()
        val email = uiState.email.trim()
        val password = uiState.password

        if (username.length < 3 || username.contains(" ")) {
            uiState = uiState.copy(errorMessage = "Username minimal 3 karakter dan tanpa spasi")
            return
        }
        if (!email.contains("@")) {
            uiState = uiState.copy(errorMessage = "Format email tidak valid")
            return
        }
        if (password.length < 8) {
            uiState = uiState.copy(errorMessage = "Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repositoryAuth.register(username, email, password).fold(
                onSuccess = { response ->
                    uiState = uiState.copy(
                        isLoading = false,
                        successMessage = response.message.ifBlank { "Registrasi berhasil! Silakan login." }
                    )
                    onSuccess()
                },
                onFailure = { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Registrasi gagal"
                    )
                }
            )
        }
    }
}
