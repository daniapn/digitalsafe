package com.kelompok.digitalsafe.ui.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.Profile
import com.kelompok.digitalsafe.data.repository.AuthRepository
import com.kelompok.digitalsafe.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val isLoading: Boolean = true,
    val profile: Profile? = null,
    val isUploading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null
)

class ProfilViewModel : ViewModel() {
    private val profileRepo = ProfileRepository()
    private val authRepo = AuthRepository()

    private val _state = MutableStateFlow(ProfilUiState())
    val state: StateFlow<ProfilUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                _state.update { it.copy(isLoading = false, profile = profileRepo.getMyProfile()) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat profil") }
            }
        }
    }

    fun uploadAvatar(bytes: ByteArray) {
        viewModelScope.launch {
            _state.update { it.copy(isUploading = true, error = null) }
            try {
                profileRepo.uploadAvatar(bytes)
                _state.update { it.copy(isUploading = false, profile = profileRepo.getMyProfile()) }
            } catch (e: Exception) {
                _state.update { it.copy(isUploading = false, error = e.message ?: "Gagal mengunggah foto") }
            }
        }
    }

    // UPDATE: ubah nama lengkap
    fun updateName(name: String) {
        if (name.isBlank()) {
            _state.update { it.copy(error = "Nama tidak boleh kosong") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            try {
                profileRepo.updateFullName(name.trim())
                _state.update { it.copy(isSaving = false, profile = profileRepo.getMyProfile()) }
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false, error = e.message ?: "Gagal menyimpan profil") }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                authRepo.signOut()
            } catch (e: Exception) {
                // tetap lanjut keluar
            }
            onDone()
        }
    }
}
