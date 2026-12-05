package com.kelompok.digitalsafe.ui.materi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateriListScreen(
    onOpenContent: (String) -> Unit,
    onAddContent: () -> Unit,
    vm: MateriViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    // Muat ulang setiap layar tampil (agar materi baru langsung muncul)
    OnResume { vm.load() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Materi Edukasi",
            actions = {
                if (state.isAdmin) {
                    IconButton(onClick = onAddContent) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah materi")
                    }
                }
            }
        )

        // Filter kategori (LazyRow)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedCategoryId == null,
                    onClick = { vm.selectCategory(null) },
                    label = { Text("Semua") }
                )
            }
            items(state.categories, key = { it.id }) { category ->
                FilterChip(
                    selected = state.selectedCategoryId == category.id,
                    onClick = { vm.selectCategory(category.id) },
                    label = { Text(category.categoryName) }
                )
            }
        }

        // Daftar materi (LazyColumn)
        when {
            state.isLoading && state.contents.isEmpty() -> LoadingBox()
            state.error != null -> ErrorText(state.error ?: "", onRetry = { vm.load() })
            state.contents.isEmpty() -> EmptyText("Belum ada materi pada kategori ini")
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.contents, key = { it.id }) { content ->
                    ContentCard(content = content, onClick = { onOpenContent(content.id) })
                }
            }
        }
    }
}
