package com.kelompok.digitalsafe.ui.cekkeamanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.SecurityAssessment
import com.kelompok.digitalsafe.data.repository.SecurityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SecurityHistoryState(
    val isLoading: Boolean = true,
    val items: List<SecurityAssessment> = emptyList(),
    val error: String? = null
)

class SecurityHistoryViewModel : ViewModel() {
    private val repo = SecurityRepository()

    private val _state = MutableStateFlow(SecurityHistoryState())
    val state: StateFlow<SecurityHistoryState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                _state.update { it.copy(isLoading = false, items = repo.getHistory()) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat riwayat")
                }
            }
        }
    }
}
