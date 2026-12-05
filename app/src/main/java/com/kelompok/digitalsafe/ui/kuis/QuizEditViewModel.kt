package com.kelompok.digitalsafe.ui.kuis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.Category
import com.kelompok.digitalsafe.data.model.NewQuiz
import com.kelompok.digitalsafe.data.model.NewQuizQuestion
import com.kelompok.digitalsafe.data.model.QuizUpdate
import com.kelompok.digitalsafe.data.repository.ContentRepository
import com.kelompok.digitalsafe.data.repository.QuizRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

// Satu soal di dalam form (belum disimpan ke database)
data class QuestionDraft(
    val key: String = UUID.randomUUID().toString(),
    val question: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correct: String = "A",
    val explanation: String = ""
)

data class QuizEditState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val title: String = "",
    val description: String = "",
    val categoryId: Long? = null,
    val questions: List<QuestionDraft> = listOf(QuestionDraft()),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

class QuizEditViewModel : ViewModel() {
    private val quizRepo = QuizRepository()
    private val contentRepo = ContentRepository()

    private val _state = MutableStateFlow(QuizEditState())
    val state: StateFlow<QuizEditState> = _state.asStateFlow()

    private var started = false

    // quizId == null -> kuis baru, selain itu -> edit
    fun start(quizId: String?) {
        if (started) return
        started = true
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val categories = contentRepo.getCategories()
                if (quizId == null) {
                    _state.update {
                        it.copy(isLoading = false, categories = categories,
                            categoryId = categories.firstOrNull()?.id)
                    }
                } else {
                    val quiz = quizRepo.getQuiz(quizId)
                    val drafts = quizRepo.getQuestions(quizId).map { q ->
                        QuestionDraft(
                            question = q.question,
                            optionA = q.optionA ?: "",
                            optionB = q.optionB ?: "",
                            optionC = q.optionC ?: "",
                            optionD = q.optionD ?: "",
                            correct = q.correctAnswer,
                            explanation = q.explanation ?: ""
                        )
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            categories = categories,
                            title = quiz.title,
                            description = quiz.description ?: "",
                            categoryId = quiz.categoryId,
                            questions = drafts.ifEmpty { listOf(QuestionDraft()) }
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat data") }
            }
        }
    }

    fun setTitle(v: String) = _state.update { it.copy(title = v) }
    fun setDescription(v: String) = _state.update { it.copy(description = v) }
    fun setCategory(id: Long) = _state.update { it.copy(categoryId = id) }

    fun updateQuestion(key: String, change: (QuestionDraft) -> QuestionDraft) {
        _state.update { s ->
            s.copy(questions = s.questions.map { if (it.key == key) change(it) else it })
        }
    }

    fun addQuestion() = _state.update { it.copy(questions = it.questions + QuestionDraft()) }

    fun removeQuestion(key: String) {
        _state.update { s ->
            if (s.questions.size <= 1) s
            else s.copy(questions = s.questions.filter { it.key != key })
        }
    }

    fun save(quizId: String?) {
        val s = _state.value
        val categoryId = s.categoryId
        if (s.title.isBlank()) { fail("Judul kuis wajib diisi"); return }
        if (categoryId == null) { fail("Pilih kategori"); return }
        if (s.questions.any {
                it.question.isBlank() || it.optionA.isBlank() || it.optionB.isBlank() ||
                        it.optionC.isBlank() || it.optionD.isBlank()
            }) {
            fail("Setiap soal harus punya pertanyaan dan keempat pilihan")
            return
        }

        val id = quizId ?: UUID.randomUUID().toString()
        val questions = s.questions.map {
            NewQuizQuestion(
                quizId = id,
                question = it.question.trim(),
                optionA = it.optionA.trim(),
                optionB = it.optionB.trim(),
                optionC = it.optionC.trim(),
                optionD = it.optionD.trim(),
                correctAnswer = it.correct,
                explanation = it.explanation.trim()
            )
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            try {
                if (quizId == null) {
                    quizRepo.createQuiz(
                        NewQuiz(id, categoryId, s.title.trim(), s.description.trim()),
                        questions
                    )
                } else {
                    quizRepo.updateQuiz(
                        id,
                        QuizUpdate(categoryId, s.title.trim(), s.description.trim()),
                        questions
                    )
                }
                _state.update { it.copy(isSaving = false, saved = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSaving = false, error = e.message ?: "Gagal menyimpan. Pastikan akun ini admin.")
                }
            }
        }
    }

    private fun fail(message: String) = _state.update { it.copy(error = message) }
}
