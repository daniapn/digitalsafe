package com.kelompok.digitalsafe.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = "Email dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                repo.signIn(email, password)
                _state.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = friendlyMessage(e)) }
            }
        }
    }

    fun register(fullName: String, email: String, password: String) {
        when {
            fullName.isBlank() || email.isBlank() || password.isBlank() -> {
                _state.update { it.copy(error = "Semua kolom wajib diisi") }
                return
            }
            password.length < 6 -> {
                _state.update { it.copy(error = "Password minimal 6 karakter") }
                return
            }
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                repo.signUp(email, password, fullName.trim())
                _state.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = friendlyMessage(e)) }
            }
        }
    }

    // Dipanggil setelah layar berpindah, agar tidak berpindah berulang kali
    fun consumeSuccess() {
        _state.update { it.copy(isSuccess = false) }
    }

    private fun friendlyMessage(e: Exception): String {
        val msg = e.message ?: ""
        return when {
            msg.contains("Invalid login", ignoreCase = true) -> "Email atau password salah"
            msg.contains("already", ignoreCase = true) -> "Email sudah terdaftar"
            msg.contains("Unable to resolve", ignoreCase = true) ||
                    msg.contains("timeout", ignoreCase = true) -> "Tidak ada koneksi internet"
            else -> msg.ifBlank { "Terjadi kesalahan" }
        }
    }
}
