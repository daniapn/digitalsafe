package com.kelompok.digitalsafe.ui.cekkeamanan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.data.model.ChecklistItem
import com.kelompok.digitalsafe.ui.common.EmptyText
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.OnResume
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun SecurityManageScreen(onBack: () -> Unit, vm: SecurityManageViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    // State dialog tambah/edit
    var showEditor by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var question by remember { mutableStateOf("") }
    var recommendation by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    // State dialog hapus
    var toDelete by remember { mutableStateOf<ChecklistItem?>(null) }

    OnResume { vm.load() }

    // item == null -> form kosong (tambah), selain itu -> form terisi (edit)
    fun openEditor(item: ChecklistItem?) {
        editingId = item?.id
        question = item?.question ?: ""
        recommendation = item?.recommendation ?: ""
        category = item?.category ?: ""
        showEditor = true
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editingId == null) "Tambah pertanyaan" else "Edit pertanyaan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Pertanyaan") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = recommendation,
                        onValueChange = { recommendation = it },
                        label = { Text("Rekomendasi jika dijawab Tidak") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Kategori (Akun, Perangkat, ...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.save(editingId, question, recommendation, category)
                    showEditor = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Batal") }
            }
        )
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus pertanyaan?") },
            text = { Text(item.question) },
            confirmButton = {
                TextButton(onClick = { vm.delete(item.id); toDelete = null }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Batal") }
            }
        )
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Kelola Pertanyaan",
            onBack = onBack,
            actions = {
                IconButton(onClick = { openEditor(null) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah pertanyaan")
                }
            }
        )

        state.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        when {
            state.isLoading && state.items.isEmpty() -> LoadingBox()
            state.items.isEmpty() && state.error != null -> ErrorText(state.error ?: "", onRetry = { vm.load() })
            state.items.isEmpty() -> EmptyText("Belum ada pertanyaan. Tekan + untuk menambah.")
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.question,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!item.category.isNullOrBlank()) {
                                    Text(
                                        "Kategori: ${item.category}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (!item.recommendation.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Rekomendasi: ${item.recommendation}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            IconButton(onClick = { openEditor(item) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit pertanyaan")
                            }
                            IconButton(onClick = { toDelete = item }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus pertanyaan")
                            }
                        }
                    }
                }
            }
        }
    }
}
