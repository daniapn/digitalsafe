package com.kelompok.digitalsafe.ui.profil

import androidx.compose.runtime.Composable
import com.kelompok.digitalsafe.ui.common.StubScreen

@Composable
fun ProfilScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenQuizHistory: () -> Unit,
    onOpenSecurityHistory: () -> Unit
) = StubScreen("Profil")
