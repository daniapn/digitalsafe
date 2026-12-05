package com.kelompok.digitalsafe.ui.materi

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kelompok.digitalsafe.ui.common.ScreenHeader
import com.kelompok.digitalsafe.ui.common.uriToJpegBytes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMateriScreen(
    onBack: () -> Unit,
    contentId: String? = null,            // null = tambah, terisi = edit
    vm: AddMateriViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val isEdit = contentId != null

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) imageUri = uri }

    // Mode edit: muat data lama lalu isi form
    LaunchedEffect(contentId) { if (contentId != null) vm.loadExisting(contentId) }
    LaunchedEffect(state.existing) {
        state.existing?.let {
            title = it.title
            content = it.content
            categoryId = it.categoryId
        }
    }
    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    // Pratinjau: gambar baru yang dipilih, jika tidak ada pakai gambar lama
    val preview: Any? = imageUri ?: state.existing?.imageUrl?.takeIf { it.isNotBlank() }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = if (isEdit) "Edit Materi" else "Tambah Materi", onBack = onBack)

        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul materi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Kategori", style = MaterialTheme.typography.titleSmall)
            LazyRow(
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.categories, key = { it.id }) { category ->
                    FilterChip(
                        selected = categoryId == category.id,
                        onClick = { categoryId = category.id },
                        label = { Text(category.categoryName) }
                    )
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Isi materi") },
                minLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Text(if (preview == null) "Pilih gambar" else "Ganti gambar")
            }

            preview?.let {
                AsyncImage(
                    model = it,
                    contentDescription = "Pratinjau gambar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                )
            }

            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    val bytes = imageUri?.let { uriToJpegBytes(context, it) }
                    vm.save(contentId, title, content, categoryId, bytes)
                },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        state.isSaving -> "Menyimpan..."
                        isEdit -> "Simpan perubahan"
                        else -> "Simpan materi"
                    }
                )
            }
        }
    }
}

