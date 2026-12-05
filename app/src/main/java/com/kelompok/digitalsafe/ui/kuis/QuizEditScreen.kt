package com.kelompok.digitalsafe.ui.kuis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizEditScreen(
    quizId: String?,                 // null = kuis baru
    onBack: () -> Unit,
    vm: QuizEditViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(quizId) { vm.start(quizId) }
    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (quizId == null) "Tambah Kuis" else "Edit Kuis",
            onBack = onBack
        )

        if (state.isLoading) {
            LoadingBox()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Field("Judul kuis", state.title) { vm.setTitle(it) }
                        Field("Deskripsi", state.description, minLines = 2) { vm.setDescription(it) }
                        Text("Kategori", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.categories, key = { it.id }) { category ->
                                FilterChip(
                                    selected = state.categoryId == category.id,
                                    onClick = { vm.setCategory(category.id) },
                                    label = { Text(category.categoryName) }
                                )
                            }
                        }
                        Text(
                            "Pertanyaan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                itemsIndexed(state.questions, key = { _, q -> q.key }) { index, q ->
                    QuestionEditor(
                        index = index,
                        q = q,
                        canDelete = state.questions.size > 1,
                        onChange = { change -> vm.updateQuestion(q.key, change) },
                        onDelete = { vm.removeQuestion(q.key) }
                    )
                }

                item {
                    OutlinedButton(onClick = { vm.addQuestion() }, modifier = Modifier.fillMaxWidth()) {
                        Text("+ Tambah soal")
                    }
                }
                item {
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
                item {
                    Button(
                        onClick = { vm.save(quizId) },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isSaving) "Menyimpan..." else "Simpan kuis")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionEditor(
    index: Int,
    q: QuestionDraft,
    canDelete: Boolean,
    onChange: ((QuestionDraft) -> QuestionDraft) -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Soal ${index + 1}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus soal")
                    }
                }
            }
            Field("Pertanyaan", q.question, minLines = 2) { v -> onChange { it.copy(question = v) } }
            Field("Pilihan A", q.optionA) { v -> onChange { it.copy(optionA = v) } }
            Field("Pilihan B", q.optionB) { v -> onChange { it.copy(optionB = v) } }
            Field("Pilihan C", q.optionC) { v -> onChange { it.copy(optionC = v) } }
            Field("Pilihan D", q.optionD) { v -> onChange { it.copy(optionD = v) } }

            Text("Jawaban benar", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A", "B", "C", "D").forEach { option ->
                    FilterChip(
                        selected = q.correct == option,
                        onClick = { onChange { it.copy(correct = option) } },
                        label = { Text(option) }
                    )
                }
            }
            Field("Pembahasan (opsional)", q.explanation, minLines = 2) { v ->
                onChange { it.copy(explanation = v) }
            }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    minLines: Int = 1,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        minLines = minLines,
        modifier = Modifier.fillMaxWidth()
    )
}
