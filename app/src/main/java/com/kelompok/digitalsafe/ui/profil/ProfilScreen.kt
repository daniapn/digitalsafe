package com.kelompok.digitalsafe.ui.profil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kelompok.digitalsafe.ui.common.LoadingBox
import com.kelompok.digitalsafe.ui.common.ScreenHeader
import com.kelompok.digitalsafe.ui.common.uriToJpegBytes

@Composable
fun ProfilScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenQuizHistory: () -> Unit,
    onOpenSecurityHistory: () -> Unit,
    vm: ProfilViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) { vm.load() }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uriToJpegBytes(context, uri)?.let { vm.uploadAvatar(it) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Profil", onBack = onBack)

        if (state.isLoading && state.profile == null) {
            LoadingBox()
        } else {
            val profile = state.profile
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Foto profil
                Box(
                    Modifier.size(110.dp).clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!profile?.avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.avatarUrl,
                            contentDescription = "Foto profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !state.isUploading
                ) {
                    Text(if (state.isUploading) "Mengunggah..." else "Ganti foto")
                }

                Text(
                    profile?.fullName ?: "-",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(profile?.email ?: "-", style = MaterialTheme.typography.bodyMedium)
                if (profile?.isAdmin == true) {
                    Text("Akun admin", color = MaterialTheme.colorScheme.primary)
                }

                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenQuizHistory, modifier = Modifier.fillMaxWidth()) {
                    Text("Riwayat Kuis")
                }
                OutlinedButton(onClick = onOpenSecurityHistory, modifier = Modifier.fillMaxWidth()) {
                    Text("Riwayat Cek Keamanan")
                }
                Button(
                    onClick = { vm.logout(onLoggedOut) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Keluar (Logout)")
                }
            }
        }
    }
}
