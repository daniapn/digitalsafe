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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun QuizPlayScreen(
    quizId: String,
    onBack: () -> Unit,
    vm: QuizPlayViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(quizId) { vm.load(quizId) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (state.score == null) "Kerjakan Kuis" else "Hasil Kuis",
            onBack = onBack
        )
        when {
            state.isLoading -> LoadingBox()
            state.score != null -> QuizResultContent(state, onFinish = onBack)
            else -> QuizQuestionsContent(
                state = state,
                onSelect = { questionId, option -> vm.select(questionId, option) },
                onSubmit = { vm.submit(quizId) }
            )
        }
    }
}

@Composable
private fun QuizQuestionsContent(
    state: QuizPlayState,
    onSelect: (String, String) -> Unit,
    onSubmit: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(state.questions, key = { _, q -> q.id }) { index, q ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "${index + 1}. ${q.question}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    val options = listOf(
                        "A" to q.optionA,
                        "B" to q.optionB,
                        "C" to q.optionC,
                        "D" to q.optionD
                    )
                    options.forEach { (key, text) ->
                        if (!text.isNullOrBlank()) {
                            Row(
                                Modifier.fillMaxWidth().clickable { onSelect(q.id, key) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = state.answers[q.id] == key,
                                    onClick = { onSelect(q.id, key) }
                                )
                                Text("$key. $text", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
        item {
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            Button(
                onClick = onSubmit,
                enabled = !state.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isSubmitting) "Mengirim..." else "Kirim jawaban")
            }
        }
    }
}

@Composable
private fun QuizResultContent(state: QuizPlayState, onFinish: () -> Unit) {
    val score = state.score ?: 0
    val correct = state.results.count { it.isCorrect }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Skor kamu", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "$score",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("$correct dari ${state.results.size} jawaban benar")
                }
            }
        }
        itemsIndexed(state.results, key = { _, r -> r.question.id }) { index, r ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        "${index + 1}. ${r.question.question}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (r.isCorrect) "Jawabanmu benar (${r.selected})"
                        else "Jawabanmu salah (${r.selected}). Jawaban benar: ${r.question.correctAnswer}",
                        color = if (r.isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    if (!r.question.explanation.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Pembahasan: ${r.question.explanation}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Selesai") }
        }
    }
}
