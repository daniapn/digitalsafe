package com.kelompok.digitalsafe.ui.materi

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

data class MateriUiState(
    val isLoading: Boolean = true,
    val categories: List<Category> = emptyList(),
    val contents: List<EducationalContent> = emptyList(),
    val selectedCategoryId: Long? = null,
    val isAdmin: Boolean = false,
    val error: String? = null
)

class MateriViewModel : ViewModel() {
    private val repo = ContentRepository()
    private val profileRepo = ProfileRepository()

    private val _state = MutableStateFlow(MateriUiState())
    val state: StateFlow<MateriUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val categories = repo.getCategories()
                val admin = profileRepo.isAdmin()
                val contents = repo.getContents(categoryId = _state.value.selectedCategoryId)
                _state.update {
                    it.copy(
                        isLoading = false,
                        categories = categories,
                        contents = contents,
                        isAdmin = admin
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat materi")
                }
            }
        }
    }

    fun selectCategory(id: Long?) {
        _state.update { it.copy(selectedCategoryId = id) }
        load()
    }
}
