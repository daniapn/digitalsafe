package com.kelompok.digitalsafe.ui.materi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.EducationalContent
import com.kelompok.digitalsafe.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MateriDetailState(
    val isLoading: Boolean = true,
    val content: EducationalContent? = null,
    val error: String? = null
)

class MateriDetailViewModel : ViewModel() {
    private val repo = ContentRepository()

    private val _state = MutableStateFlow(MateriDetailState())
    val state: StateFlow<MateriDetailState> = _state.asStateFlow()

    fun load(id: String) {
        viewModelScope.launch {
            _state.update { MateriDetailState(isLoading = true) }
            try {
                val content = repo.getContent(id)
                _state.update { it.copy(isLoading = false, content = content) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat materi")
                }
            }
        }
    }
}
