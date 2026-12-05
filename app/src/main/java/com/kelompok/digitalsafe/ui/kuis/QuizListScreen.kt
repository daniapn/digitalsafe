package com.kelompok.digitalsafe.ui.kuis

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.kelompok.digitalsafe.data.model.Quiz
import com.kelompok.digitalsafe.ui.common.EmptyText
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.OnResume
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun QuizListScreen(
    onOpenQuiz: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onAddQuiz: () -> Unit,
    onEditQuiz: (String) -> Unit,
    vm: QuizViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    var toDelete by remember { mutableStateOf<Quiz?>(null) }

    // Muat ulang setiap layar tampil (setelah tambah/edit di layar lain)
    OnResume { vm.load() }

    toDelete?.let { quiz ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus kuis?") },
            text = { Text("Kuis \"${quiz.title}\" beserta soal dan riwayat pengerjaannya akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(quiz.id); toDelete = null }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Batal") }
            }
        )
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Kuis Literasi Digital",
            actions = {
                if (state.isAdmin) {
                    IconButton(onClick = onAddQuiz) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah kuis")
                    }
                }
                IconButton(onClick = onOpenHistory) {
                    Icon(Icons.Filled.History, contentDescription = "Riwayat kuis")
                }
            }
        )
        when {
            state.isLoading && state.quizzes.isEmpty() -> LoadingBox()
            state.error != null -> ErrorText(state.error ?: "", onRetry = { vm.load() })
            state.quizzes.isEmpty() -> EmptyText("Belum ada kuis")
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.quizzes, key = { it.id }) { quiz ->
                    Card(Modifier.fillMaxWidth().clickable { onOpenQuiz(quiz.id) }) {
                        Row(
                            Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    quiz.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!quiz.description.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(quiz.description, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (state.isAdmin) {
                                IconButton(onClick = { onEditQuiz(quiz.id) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit kuis")
                                }
                                IconButton(onClick = { toDelete = quiz }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus kuis")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
