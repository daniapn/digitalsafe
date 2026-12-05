package com.kelompok.digitalsafe.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.digitalsafe.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Menentukan layar pertama: sudah login -> Beranda, belum -> Login
class AppViewModel : ViewModel() {
    private val repo = AuthRepository()

    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute.asStateFlow()

    init {
        viewModelScope.launch {
            val loggedIn = try { repo.hasSession() } catch (e: Exception) { false }
            _startRoute.value = if (loggedIn) Routes.HOME else Routes.LOGIN
        }
    }
}
