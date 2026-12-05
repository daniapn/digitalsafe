package com.kelompok.digitalsafe.ui.kuis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.QuizQuestion
import com.kelompok.digitalsafe.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuestionResult(
    val question: QuizQuestion,
    val selected: String?,
    val isCorrect: Boolean
)

data class QuizPlayState(
    val isLoading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val answers: Map<String, String> = emptyMap(),   // questionId -> "A".."D"
    val isSubmitting: Boolean = false,
    val score: Int? = null,                           // null = belum selesai
    val results: List<QuestionResult> = emptyList(),
    val error: String? = null
)

class QuizPlayViewModel : ViewModel() {
    private val repo = QuizRepository()

    private val _state = MutableStateFlow(QuizPlayState())
    val state: StateFlow<QuizPlayState> = _state.asStateFlow()

    fun load(quizId: String) {
        viewModelScope.launch {
            _state.update { QuizPlayState(isLoading = true) }
            try {
                val questions = repo.getQuestions(quizId)
                _state.update { it.copy(isLoading = false, questions = questions) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat soal")
                }
            }
        }
    }

    fun select(questionId: String, option: String) {
        _state.update { it.copy(answers = it.answers + (questionId to option), error = null) }
    }

    fun submit(quizId: String) {
        val current = _state.value
        if (current.answers.size < current.questions.size) {
            _state.update { it.copy(error = "Jawab semua pertanyaan terlebih dahulu") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }

            // Hitung skor (0 - 100)
            val results = current.questions.map { q ->
                val selected = current.answers[q.id]
                QuestionResult(q, selected, selected == q.correctAnswer)
            }
            val correct = results.count { it.isCorrect }
            val score = if (results.isEmpty()) 0 else correct * 100 / results.size

            try {
                repo.saveAttempt(quizId, score)          // CREATE ke quiz_attempts
                _state.update {
                    it.copy(isSubmitting = false, score = score, results = results)
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSubmitting = false, error = e.message ?: "Gagal menyimpan hasil")
                }
            }
        }
    }
}
