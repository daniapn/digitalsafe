package com.kelompok.digitalsafe.ui.cekkeamanan

import androidx.compose.runtime.Composable
import com.kelompok.digitalsafe.ui.common.StubScreen

@Composable
fun SecurityCheckScreen(onOpenHistory: () -> Unit) = StubScreen("Cek Keamanan")

@Composable
fun SecurityHistoryScreen(onBack: () -> Unit) = StubScreen("Riwayat Cek Keamanan")
