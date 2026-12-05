package com.kelompok.digitalsafe.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.kelompok.digitalsafe.ui.auth.LoginScreen
import com.kelompok.digitalsafe.ui.auth.RegisterScreen
import com.kelompok.digitalsafe.ui.bookmark.BookmarkScreen
import com.kelompok.digitalsafe.ui.cekkeamanan.SecurityCheckScreen
import com.kelompok.digitalsafe.ui.cekkeamanan.SecurityHistoryScreen
import com.kelompok.digitalsafe.ui.cekkeamanan.SecurityManageScreen
import com.kelompok.digitalsafe.ui.home.HomeScreen
import com.kelompok.digitalsafe.ui.kuis.QuizHistoryScreen
import com.kelompok.digitalsafe.ui.kuis.QuizListScreen
import com.kelompok.digitalsafe.ui.kuis.QuizPlayScreen
import com.kelompok.digitalsafe.ui.kuis.QuizEditScreen
import com.kelompok.digitalsafe.ui.materi.AddMateriScreen
import com.kelompok.digitalsafe.ui.materi.MateriDetailScreen
import com.kelompok.digitalsafe.ui.materi.MateriListScreen
import com.kelompok.digitalsafe.ui.profil.ProfilScreen

// Pindah antar tab bottom bar tanpa menumpuk back stack
fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startRoute: String,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = startRoute, modifier = modifier) {

        // ----- Auth -----
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onGoToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // ----- Beranda -----
        composable(Routes.HOME) {
            HomeScreen(
                onOpenContent = { id -> navController.navigate(Routes.materiDetail(id)) },
                onOpenProfile = { navController.navigate(Routes.PROFIL) },
                onOpenMateri = { navController.navigateTab(Routes.MATERI) },
                onOpenQuiz = { navController.navigateTab(Routes.KUIS) },
                onOpenCheck = { navController.navigateTab(Routes.CEK) }
            )
        }

        // ----- Materi -----
        composable(Routes.MATERI) {
            MateriListScreen(
                onOpenContent = { id -> navController.navigate(Routes.materiDetail(id)) },
                onAddContent = { navController.navigate(Routes.MATERI_ADD) }
            )
        }
        composable(Routes.MATERI_DETAIL) { entry ->
            MateriDetailScreen(
                contentId = entry.arguments?.getString("id") ?: "",
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.materiEdit(id)) }
            )
        }
        composable(Routes.MATERI_ADD) {
            AddMateriScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.MATERI_EDIT) { entry ->
            AddMateriScreen(
                contentId = entry.arguments?.getString("id"),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MATERI_ADD) {
            AddMateriScreen(onBack = { navController.popBackStack() })
        }

        // ----- Kuis -----
        composable(Routes.KUIS) {
            QuizListScreen(
                onOpenQuiz = { id -> navController.navigate(Routes.kuisKerja(id)) },
                onOpenHistory = { navController.navigate(Routes.KUIS_RIWAYAT) },
                onAddQuiz = { navController.navigate(Routes.kuisEdit()) },
                onEditQuiz = { id -> navController.navigate(Routes.kuisEdit(id)) }
            )
        }
        composable(Routes.KUIS_EDIT) { entry ->
            QuizEditScreen(
                quizId = entry.arguments?.getString("id")?.takeIf { it != "new" },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.KUIS_KERJA) { entry ->
            QuizPlayScreen(
                quizId = entry.arguments?.getString("id") ?: "",
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.KUIS_RIWAYAT) {
            QuizHistoryScreen(onBack = { navController.popBackStack() })
        }

        // ----- Bookmark -----
        composable(Routes.BOOKMARK) {
            BookmarkScreen(
                onOpenContent = { id -> navController.navigate(Routes.materiDetail(id)) }
            )
        }

        // ----- Cek Keamanan -----
        composable(Routes.CEK) {
            SecurityCheckScreen(
                onOpenHistory = { navController.navigate(Routes.CEK_RIWAYAT) },
                onManage = { navController.navigate(Routes.CEK_KELOLA) }
            )
        }
        composable(Routes.CEK_KELOLA) {
            SecurityManageScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CEK_RIWAYAT) {
            SecurityHistoryScreen(onBack = { navController.popBackStack() })
        }

        // ----- Profil -----
        composable(Routes.PROFIL) {
            ProfilScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onOpenQuizHistory = { navController.navigate(Routes.KUIS_RIWAYAT) },
                onOpenSecurityHistory = { navController.navigate(Routes.CEK_RIWAYAT) }
            )
        }
    }
}
