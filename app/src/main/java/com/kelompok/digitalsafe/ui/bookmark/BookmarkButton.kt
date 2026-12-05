package com.kelompok.digitalsafe.ui.bookmark

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

// Dipakai oleh MateriDetailScreen (Anggota 1)
@Composable
fun BookmarkButton(
    contentId: String,
    modifier: Modifier = Modifier,
    vm: BookmarkButtonViewModel = viewModel(key = "bookmark_$contentId")
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(contentId) { vm.load(contentId) }

    IconButton(onClick = { vm.toggle() }, enabled = !state.isBusy, modifier = modifier) {
        Icon(
            imageVector = if (state.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = if (state.isBookmarked) "Hapus dari bookmark" else "Simpan ke bookmark"
        )
    }
}
