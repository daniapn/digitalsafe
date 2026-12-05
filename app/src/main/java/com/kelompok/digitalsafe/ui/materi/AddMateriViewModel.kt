package com.kelompok.digitalsafe.ui.materi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.model.Category
import com.kelompok.digitalsafe.data.model.ContentUpdate
import com.kelompok.digitalsafe.data.model.EducationalContent
import com.kelompok.digitalsafe.data.model.NewContent
import com.kelompok.digitalsafe.data.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddMateriState(
    val categories: List<Category> = emptyList(),
    val existing: EducationalContent? = null,   // terisi saat mode edit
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

    // Mode edit: muat materi yang akan diubah
    fun loadExisting(id: String) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(existing = repo.getContent(id)) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Gagal memuat materi") }
            }
        }
    }

    // contentId == null -> tambah baru, selain itu -> edit
    fun save(
        contentId: String?,
        title: String,
        content: String,
        categoryId: Long?,
        imageBytes: ByteArray?
    ) {
        if (title.isBlank() || content.isBlank() || categoryId == null) {
            _state.update { it.copy(error = "Judul, kategori, dan isi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            try {
                if (contentId == null) {
                    val imageUrl = imageBytes?.let { repo.uploadImage(it) }
                    repo.addContent(
                        NewContent(categoryId, title.trim(), content.trim(), imageUrl)
                    )
                } else {
                    val old = _state.value.existing
                    val newUrl = imageBytes?.let { repo.uploadImage(it) }
                    repo.updateContent(
                        contentId,
                        ContentUpdate(categoryId, title.trim(), content.trim(), newUrl ?: old?.imageUrl)
                    )
                    // gambar diganti -> hapus file lama
                    if (newUrl != null) old?.imageUrl?.takeIf { it.isNotBlank() }
                        ?.let { repo.deleteImageByUrl(it) }
                }
                _state.update { it.copy(isSaving = false, saved = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSaving = false, error = e.message ?: "Gagal menyimpan. Pastikan akun ini admin.")
                }
            }
        }
    }
}

