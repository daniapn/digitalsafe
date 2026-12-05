package com.kelompok.digitalsafe.ui.materi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.Category
import com.kelompok.digitalsafe.data.model.NewContent
import com.kelompok.digitalsafe.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddMateriState(
    val categories: List<Category> = emptyList(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

class AddMateriViewModel : ViewModel() {
    private val repo = ContentRepository()

    private val _state = MutableStateFlow(AddMateriState())
    val state: StateFlow<AddMateriState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _state.update { it.copy(categories = repo.getCategories()) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Gagal memuat kategori") }
            }
        }
    }

    fun save(title: String, content: String, categoryId: Long?, imageBytes: ByteArray?) {
        if (title.isBlank() || content.isBlank() || categoryId == null) {
            _state.update { it.copy(error = "Judul, kategori, dan isi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            try {
                // 1) upload gambar (jika ada) -> dapat URL
                val imageUrl = imageBytes?.let { repo.uploadImage(it) }
                // 2) insert materi dengan image_url
                repo.addContent(
                    NewContent(
                        categoryId = categoryId,
                        title = title.trim(),
                        content = content.trim(),
                        imageUrl = imageUrl
                    )
                )
                _state.update { it.copy(isSaving = false, saved = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Gagal menyimpan. Pastikan akun ini admin."
                    )
                }
            }
        }
    }
}
