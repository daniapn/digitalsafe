package com.kelompok.digitalsafe.ui.materi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kelompok.digitalsafe.ui.bookmark.BookmarkButton
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.OnResume
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun MateriDetailScreen(
    contentId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    vm: MateriDetailViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    var showDelete by remember { mutableStateOf(false) }

    // Muat ulang saat kembali dari layar edit
    OnResume { vm.load(contentId) }
    LaunchedEffect(state.deleted) { if (state.deleted) onBack() }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Hapus materi?") },
            text = { Text("Materi akan dihapus permanen, termasuk dari daftar bookmark semua pengguna.") },
            confirmButton = {
                TextButton(onClick = { showDelete = false; vm.delete() }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Batal") }
            }
        )
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Detail Materi",
            onBack = onBack,
            actions = {
                if (state.isAdmin) {
                    IconButton(onClick = { onEdit(contentId) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit materi")
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus materi")
                    }
                }
                BookmarkButton(contentId = contentId)
            }
        )

        val content = state.content
        when {
            state.isLoading -> LoadingBox()
            state.error != null -> ErrorText(state.error ?: "", onRetry = { vm.load(contentId) })
            content != null -> Column(Modifier.verticalScroll(rememberScrollState())) {
                if (!content.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = content.imageUrl,
                        contentDescription = content.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                    )
                }
                Column(Modifier.padding(16.dp)) {
                    Text(
                        content.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(content.content, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

