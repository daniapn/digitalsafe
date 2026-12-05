package com.kelompok.digitalsafe.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.Category
import com.kelompok.digitalsafe.data.model.EducationalContent
import com.kelompok.digitalsafe.data.repository.ContentRepository
import com.kelompok.digitalsafe.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val categories: List<Category> = emptyList(),
    val latest: List<EducationalContent> = emptyList(),
    val error: String? = null
)

class HomeViewModel : ViewModel() {
    private val contentRepo = ContentRepository()
    private val profileRepo = ProfileRepository()

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val profile = profileRepo.getMyProfile()
                val categories = contentRepo.getCategories()
                val latest = contentRepo.getContents(limit = 5)
                _state.update {
                    it.copy(
                        isLoading = false,
                        name = profile?.fullName ?: "",
                        categories = categories,
                        latest = latest
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat beranda")
                }
            }
        }
    }
}
