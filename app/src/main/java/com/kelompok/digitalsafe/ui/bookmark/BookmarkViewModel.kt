package com.kelompok.digitalsafe.ui.bookmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.BookmarkWithContent
import com.kelompok.digitalsafe.data.repository.BookmarkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookmarkUiState(
    val isLoading: Boolean = true,
    val items: List<BookmarkWithContent> = emptyList(),
    val error: String? = null
)

class BookmarkViewModel : ViewModel() {
    private val repo = BookmarkRepository()

    private val _state = MutableStateFlow(BookmarkUiState())
    val state: StateFlow<BookmarkUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                _state.update { it.copy(isLoading = false, items = repo.getBookmarks()) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Gagal memuat bookmark")
                }
            }
        }
    }

    fun remove(bookmarkId: String) {
        viewModelScope.launch {
            try {
                repo.remove(bookmarkId)
                load()
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Gagal menghapus bookmark") }
            }
        }
    }
}
