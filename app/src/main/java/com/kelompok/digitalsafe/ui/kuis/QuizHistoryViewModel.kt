package com.kelompok.digitalsafe.ui.kuis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.QuizAttemptHistory
import com.kelompok.digitalsafe.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizHistoryState(
    val isLoading: Boolean = true,
    val items: List<QuizAttemptHistory> = emptyList(),
    val error: String? = null
)

class QuizHistoryViewModel : ViewModel() {
    private val repo = QuizRepository()

    private val _state = MutableStateFlow(QuizHistoryState())
    val state: StateFlow<QuizHistoryState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                _state.update { it.copy(isLoading = false, items = repo.getHistory()) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat riwayat") }
            }
        }
    }
}
