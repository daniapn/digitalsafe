package com.kelompok.digitalsafe.ui.kuis

import androidx.compose.runtime.Composable
import com.kelompok.digitalsafe.ui.common.StubScreen

@Composable
fun QuizListScreen(onOpenQuiz: (String) -> Unit, onOpenHistory: () -> Unit) = StubScreen("Kuis")

@Composable
fun QuizPlayScreen(quizId: String, onBack: () -> Unit) = StubScreen("Kerjakan Kuis")

@Composable
fun QuizHistoryScreen(onBack: () -> Unit) = StubScreen("Riwayat Kuis")
