package com.kelompok.digitalsafe.ui.materi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kelompok.digitalsafe.ui.bookmark.BookmarkButton
import com.kelompok.digitalsafe.ui.common.ErrorText
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.ScreenHeader

@Composable
fun MateriDetailScreen(
    contentId: String,
    onBack: () -> Unit,
    vm: MateriDetailViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(contentId) { vm.load(contentId) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Detail Materi",
            onBack = onBack,
            actions = { BookmarkButton(contentId = contentId) }  // milik Anggota 3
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
