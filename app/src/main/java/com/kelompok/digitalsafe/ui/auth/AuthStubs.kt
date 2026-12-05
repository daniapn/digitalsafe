package com.kelompok.digitalsafe.ui.auth

import androidx.compose.runtime.Composable
import com.kelompok.digitalsafe.ui.common.StubScreen

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onGoToRegister: () -> Unit) = StubScreen("Login")

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBack: () -> Unit) = StubScreen("Register")
