package com.kelompok.digitalsafe.ui.cekkeamanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.ChecklistItem
import com.kelompok.digitalsafe.data.repository.ProfileRepository
import com.kelompok.digitalsafe.data.repository.SecurityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class SecurityResult(
    val score: Int,
    val riskLevel: String,
    val recommendations: List<String>
)

data class SecurityCheckState(
    val isLoading: Boolean = true,
    val items: List<ChecklistItem> = emptyList(),
    val answers: Map<Long, Boolean> = emptyMap(),
    val isAdmin: Boolean = false,
    val isSaving: Boolean = false,
    val result: SecurityResult? = null,
    val error: String? = null
)

class SecurityCheckViewModel : ViewModel() {
    private val repo = SecurityRepository()
    private val profileRepo = ProfileRepository()

    private val _state = MutableStateFlow(SecurityCheckState())
    val state: StateFlow<SecurityCheckState> = _state.asStateFlow()

    // Dipanggil dari OnResume di layar (tidak ada init)
    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val items = repo.getItems()
                val admin = profileRepo.isAdmin()
                _state.update { it.copy(isLoading = false, items = items, isAdmin = admin) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat checklist")
                }
            }
        }
    }

    fun answer(itemId: Long, yes: Boolean) {
        _state.update { it.copy(answers = it.answers + (itemId to yes), error = null) }
    }

    fun submit() {
        val current = _state.value
        if (current.items.any { current.answers[it.id] == null }) {
            _state.update { it.copy(error = "Jawab semua pertanyaan terlebih dahulu") }
            return
        }

        val yesCount = current.items.count { current.answers[it.id] == true }
        val score = if (current.items.isEmpty()) 0 else yesCount * 100 / current.items.size
        val risk = when {
            score >= 80 -> "Rendah"
            score >= 50 -> "Sedang"
            else -> "Tinggi"
        }
        val recommendations = current.items
            .filter { current.answers[it.id] == false }
            .mapNotNull { it.recommendation }

        val answersJson = buildJsonObject {
            current.items.forEach { put(it.id.toString(), current.answers[it.id] == true) }
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            try {
                repo.saveAssessment(score, risk, answersJson)
                _state.update {
                    it.copy(isSaving = false, result = SecurityResult(score, risk, recommendations))
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSaving = false, error = e.message ?: "Gagal menyimpan hasil")
                }
            }
        }
    }

    fun reset() {
        _state.update { it.copy(answers = emptyMap(), result = null, error = null) }
    }
}
