package com.kelompok.digitalsafe.ui.bookmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.repository.BookmarkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookmarkButtonState(
    val isBookmarked: Boolean = false,
    val isBusy: Boolean = false
)

class BookmarkButtonViewModel : ViewModel() {
    private val repo = BookmarkRepository()

    private val _state = MutableStateFlow(BookmarkButtonState())
    val state: StateFlow<BookmarkButtonState> = _state.asStateFlow()

    private var contentId: String = ""

    fun load(id: String) {
        contentId = id
        viewModelScope.launch {
            try {
                val saved = repo.isBookmarked(id)
                _state.update { it.copy(isBookmarked = saved) }
            } catch (e: Exception) {
                // diamkan: tombol tetap tampil sebagai belum tersimpan
            }
        }
    }

    // Jika belum tersimpan -> simpan (Create). Jika sudah -> hapus.
    fun toggle() {
        if (contentId.isEmpty() || _state.value.isBusy) return
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            try {
                if (_state.value.isBookmarked) {
                    repo.removeByContent(contentId)
                    _state.update { it.copy(isBookmarked = false, isBusy = false) }
                } else {
                    repo.add(contentId)
                    _state.update { it.copy(isBookmarked = true, isBusy = false) }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isBusy = false) }
            }
        }
    }
}
