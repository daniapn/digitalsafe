package com.kelompok.digitalsafe.ui.materi

import androidx.compose.runtime.Composable
import com.kelompok.digitalsafe.ui.common.StubScreen

@Composable
fun MateriListScreen(onOpenContent: (String) -> Unit, onAddContent: () -> Unit) = StubScreen("Materi")

@Composable
fun MateriDetailScreen(contentId: String, onBack: () -> Unit) = StubScreen("Detail Materi")

@Composable
fun AddMateriScreen(onBack: () -> Unit) = StubScreen("Tambah Materi")
