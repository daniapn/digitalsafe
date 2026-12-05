package com.kelompok.digitalsafe.ui.kuis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.Quiz
import com.kelompok.digitalsafe.data.repository.ProfileRepository
import com.kelompok.digitalsafe.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizListState(
    val isLoading: Boolean = true,
    val quizzes: List<Quiz> = emptyList(),
    val isAdmin: Boolean = false,
    val error: String? = null
)

class QuizViewModel : ViewModel() {
    private val repo = QuizRepository()
    private val profileRepo = ProfileRepository()

    private val _state = MutableStateFlow(QuizListState())
    val state: StateFlow<QuizListState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val quizzes = repo.getQuizzes()
                val admin = profileRepo.isAdmin()
                _state.update { it.copy(isLoading = false, quizzes = quizzes, isAdmin = admin) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat kuis") }
            }
        }
    }

    fun delete(quizId: String) {
        viewModelScope.launch {
            try {
                repo.deleteQuiz(quizId)
                load()
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Gagal menghapus kuis") }
            }
        }
    }
}
