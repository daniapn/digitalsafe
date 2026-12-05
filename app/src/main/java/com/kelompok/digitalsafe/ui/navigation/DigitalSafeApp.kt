package com.kelompok.digitalsafe.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kelompok.digitalsafe.ui.common.LoadingBox

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Beranda", Icons.Filled.Home),
    BottomItem(Routes.MATERI, "Materi", Icons.AutoMirrored.Filled.MenuBook),
    BottomItem(Routes.KUIS, "Kuis", Icons.Filled.Quiz),
    BottomItem(Routes.BOOKMARK, "Bookmark", Icons.Filled.Bookmark),
    BottomItem(Routes.CEK, "Cek", Icons.Filled.Security)
)

@Composable
fun DigitalSafeApp(appVm: AppViewModel = viewModel()) {
    val startRoute by appVm.startRoute.collectAsState()
    val start = startRoute
    if (start == null) {
        LoadingBox()
    } else {
        MainScaffold(start)
    }
}

@Composable
private fun MainScaffold(startRoute: String) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in Routes.bottomRoutes) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navController.navigateTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 11.sp, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        AppNavGraph(
            navController = navController,
            startRoute = startRoute,
            modifier = Modifier.padding(padding)
        )
    }
}
