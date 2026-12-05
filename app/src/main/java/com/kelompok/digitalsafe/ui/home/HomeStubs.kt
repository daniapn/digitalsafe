package com.kelompok.digitalsafe.ui.home

import androidx.compose.runtime.Composable
import com.kelompok.digitalsafe.ui.common.StubScreen

@Composable
fun HomeScreen(
    onOpenContent: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMateri: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenCheck: () -> Unit
) = StubScreen("Beranda")
