package com.kelompok.digitalsafe.ui.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.digitalsafe.ui.common.ContentCard
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.OnResume

@Composable
fun HomeScreen(
    onOpenContent: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMateri: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenCheck: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    OnResume { vm.load() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Salam dan tombol profil
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Halo, ${state.name.ifBlank { "Pengguna" }}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Yuk belajar aman di dunia digital", style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = onOpenProfile) {
                    Icon(Icons.Filled.Person, contentDescription = "Profil")
                }
            }
        }

        // Kategori (LazyRow)
        item {
            Text("Kategori Materi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.categories, key = { it.id }) { category ->
                    Card(Modifier.clickable { onOpenMateri() }) {
                        Text(
                            category.categoryName,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Akses cepat
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction("Kerjakan Kuis", Icons.Filled.Quiz, onOpenQuiz, Modifier.weight(1f))
                QuickAction("Cek Keamanan", Icons.Filled.Security, onOpenCheck, Modifier.weight(1f))
            }
        }

        // Materi terbaru (LazyColumn)
        item {
            Text("Materi Terbaru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        when {
            state.isLoading && state.latest.isEmpty() -> item { LoadingBox(Modifier.height(120.dp)) }
            state.error != null -> item { ErrorText(state.error ?: "", onRetry = { vm.load() }) }
            else -> items(state.latest, key = { it.id }) { content ->
                ContentCard(content = content, onClick = { onOpenContent(content.id) })
            }
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier.clickable { onClick() }) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
