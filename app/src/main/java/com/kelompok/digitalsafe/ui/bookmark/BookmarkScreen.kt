package com.kelompok.digitalsafe.ui.bookmark

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.ui.common.ContentCard
import com.kelompok.digitalsafe.ui.common.EmptyText
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.OnResume
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun BookmarkScreen(
    onOpenContent: (String) -> Unit,
    vm: BookmarkViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    // Muat ulang setiap layar tampil (agar bookmark baru dari detail langsung muncul)
    OnResume { vm.load() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Materi Tersimpan")
        when {
            state.isLoading && state.items.isEmpty() -> LoadingBox()
            state.error != null -> ErrorText(state.error ?: "", onRetry = { vm.load() })
            state.items.isEmpty() -> EmptyText("Belum ada materi yang disimpan")
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id }) { bookmark ->
                    val content = bookmark.content
                    if (content != null) {
                        ContentCard(
                            content = content,
                            onClick = { onOpenContent(bookmark.contentId) },
                            trailing = {
                                IconButton(onClick = { vm.remove(bookmark.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus bookmark")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
