package com.kelompok.digitalsafe.ui.kuis

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.ui.common.EmptyText
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun QuizListScreen(
    onOpenQuiz: (String) -> Unit,
    onOpenHistory: () -> Unit,
    vm: QuizViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Kuis Literasi Digital",
            actions = {
                IconButton(onClick = onOpenHistory) {
                    Icon(Icons.Filled.History, contentDescription = "Riwayat kuis")
                }
            }
        )
        when {
            state.isLoading -> LoadingBox()
            state.error != null -> ErrorText(state.error ?: "", onRetry = { vm.load() })
            state.quizzes.isEmpty() -> EmptyText("Belum ada kuis")
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.quizzes, key = { it.id }) { quiz ->
                    Card(Modifier.fillMaxWidth().clickable { onOpenQuiz(quiz.id) }) {
                        Column(Modifier.padding(16.dp)) {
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
                    }
                }
            }
        }
    }
}
