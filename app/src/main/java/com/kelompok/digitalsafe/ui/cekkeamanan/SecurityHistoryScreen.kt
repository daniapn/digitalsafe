package com.kelompok.digitalsafe.ui.cekkeamanan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.ui.common.EmptyText
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.OnResume
import com.kelompok.digitalsafe.ui.common.ScreenHeader
import com.kelompok.digitalsafe.ui.common.formatDate

@Composable
fun SecurityHistoryScreen(onBack: () -> Unit, vm: SecurityHistoryViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    OnResume { vm.load() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Riwayat Cek Keamanan", onBack = onBack)
        when {
            state.isLoading && state.items.isEmpty() -> LoadingBox()
            state.error != null -> ErrorText(state.error ?: "", onRetry = { vm.load() })
            state.items.isEmpty() -> EmptyText("Belum ada riwayat evaluasi")
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Risiko ${item.riskLevel}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = riskColor(item.riskLevel)
                                )
                                Text(
                                    formatDate(item.createdAt),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                "${item.score}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
