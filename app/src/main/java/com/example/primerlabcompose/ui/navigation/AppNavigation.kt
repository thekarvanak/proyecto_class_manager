package com.example.primerlabcompose.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.primerlabcompose.ui.screens.AboutUsScreen
import com.example.primerlabcompose.ui.screens.CalendarScreen
import com.example.primerlabcompose.ui.screens.TaskDetailsScreen
import com.example.primerlabcompose.ui.screens.TutorialPrefs
import com.example.primerlabcompose.ui.screens.TutorialScreen

/**
 * Raíz de la navegación Compose.
 * Configura el NavHost con todas las pantallas de la aplicación.
 * Si es el primer inicio muestra el tutorial; en caso contrario va directo al calendario.
 */
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()

    val startDestination = if (TutorialPrefs.isCompleted(context)) {
        Screen.Calendar.route
    } else {
        Screen.Tutorial.route
    }

    NavHost(
        navController  = navController,
        startDestination = startDestination
    ) {
        // ── Tutorial de bienvenida ────────────────────────────────────────────
        composable(route = Screen.Tutorial.route) {
            TutorialScreen(navController = navController)
        }

        // ── Pantalla Calendario ───────────────────────────────────────────────
        composable(route = Screen.Calendar.route) {
            CalendarScreen(navController = navController)
        }

        // ── Pantalla Detalle de Tarea ─────────────────────────────────────────
        composable(
            route     = Screen.TaskDetails.route,
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: 1
            TaskDetailsScreen(taskId = taskId, navController = navController)
        }

        // ── Pantalla Acerca de Nosotros ───────────────────────────────────────
        composable(route = Screen.AboutUs.route) {
            AboutUsScreen(navController = navController)
        }
    }
}

