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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.OnResume
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun SecurityCheckScreen(
    onOpenHistory: () -> Unit,
    onManage: () -> Unit,
    vm: SecurityCheckViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    // Muat ulang saat layar tampil (setelah admin mengubah pertanyaan)
    OnResume { vm.load() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Cek Keamanan Digital",
            actions = {
                if (state.isAdmin) {
                    IconButton(onClick = onManage) {
                        Icon(Icons.Filled.Edit, contentDescription = "Kelola pertanyaan")
                    }
                }
                IconButton(onClick = onOpenHistory) {
                    Icon(Icons.Filled.History, contentDescription = "Riwayat")
                }
            }
        )

        val result = state.result
        when {
            state.isLoading && state.items.isEmpty() -> LoadingBox()
            state.items.isEmpty() && state.error != null ->
                ErrorText(state.error ?: "", onRetry = { vm.load() })
            result != null -> SecurityResultContent(
                result = result,
                onRepeat = { vm.reset() },
                onHistory = onOpenHistory
            )
            else -> ChecklistContent(
                state = state,
                onAnswer = { id, yes -> vm.answer(id, yes) },
                onSubmit = { vm.submit() }
            )
        }
    }
}

@Composable
private fun ChecklistContent(
    state: SecurityCheckState,
    onAnswer: (Long, Boolean) -> Unit,
    onSubmit: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Jawab dengan jujur sesuai kebiasaanmu. Penilaian ini tidak memeriksa isi ponselmu.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        items(state.items, key = { it.id }) { item ->
            val answer = state.answers[item.id]
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(item.question, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (answer == true) {
                            Button(onClick = { onAnswer(item.id, true) }) { Text("Ya") }
                        } else {
                            OutlinedButton(onClick = { onAnswer(item.id, true) }) { Text("Ya") }
                        }
                        if (answer == false) {
                            Button(onClick = { onAnswer(item.id, false) }) { Text("Tidak") }
                        } else {
                            OutlinedButton(onClick = { onAnswer(item.id, false) }) { Text("Tidak") }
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
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isSaving) "Menyimpan..." else "Lihat hasil")
            }
        }
    }
}

@Composable
private fun SecurityResultContent(
    result: SecurityResult,
    onRepeat: () -> Unit,
    onHistory: () -> Unit
) {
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
                    Text("Skor keamanan digitalmu", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${result.score}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = riskColor(result.riskLevel)
                    )
                    Text(
                        "Tingkat risiko: ${result.riskLevel}",
                        style = MaterialTheme.typography.titleMedium,
                        color = riskColor(result.riskLevel)
                    )
                }
            }
        }
        if (result.recommendations.isEmpty()) {
            item { Text("Kebiasaan keamananmu sudah baik. Pertahankan!") }
        } else {
            item {
                Text(
                    "Rekomendasi perbaikan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(result.recommendations) { text ->
                Card(Modifier.fillMaxWidth()) {
                    Text(text, modifier = Modifier.padding(12.dp))
                }
            }
        }
        item {
            Button(onClick = onRepeat, modifier = Modifier.fillMaxWidth()) { Text("Ulangi evaluasi") }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) {
                Text("Lihat riwayat")
            }
        }
    }
}

fun riskColor(risk: String): Color = when (risk) {
    "Rendah" -> Color(0xFF2E7D32)
    "Sedang" -> Color(0xFFF9A825)
    else -> Color(0xFFC62828)
}
