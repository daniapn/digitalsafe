package com.kelompok.digitalsafe.ui.cekkeamanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.ChecklistInput
import com.kelompok.digitalsafe.data.model.ChecklistItem
import com.kelompok.digitalsafe.data.repository.SecurityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SecurityManageState(
    val isLoading: Boolean = true,
    val items: List<ChecklistItem> = emptyList(),
    val error: String? = null
)

class SecurityManageViewModel : ViewModel() {
    private val repo = SecurityRepository()

    private val _state = MutableStateFlow(SecurityManageState())
    val state: StateFlow<SecurityManageState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                _state.update { it.copy(isLoading = false, items = repo.getItems()) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat pertanyaan") }
            }
        }
    }

    // id == null -> tambah baru, selain itu -> ubah
    fun save(id: Long?, question: String, recommendation: String, category: String) {
        if (question.isBlank()) {
            _state.update { it.copy(error = "Pertanyaan tidak boleh kosong") }
            return
        }
        val input = ChecklistInput(
            question = question.trim(),
            recommendation = recommendation.trim(),
            category = category.trim()
        )
        viewModelScope.launch {
            try {
                if (id == null) repo.addItem(input) else repo.updateItem(id, input)
                load()
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Gagal menyimpan. Pastikan akun ini admin.") }
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            try {
                repo.deleteItem(id)
                load()
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Gagal menghapus pertanyaan") }
            }
        }
    }
}
