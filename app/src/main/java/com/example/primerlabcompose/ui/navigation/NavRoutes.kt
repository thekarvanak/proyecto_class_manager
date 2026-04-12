package com.example.primerlabcompose.ui.navigation

/**
 * Rutas de navegación de la aplicación.
 */
sealed class Screen(val route: String) {

    /** Tutorial de bienvenida (solo se muestra en el primer inicio) */
    object Tutorial : Screen("tutorial")

    /** Pantalla de inicio de sesión */
    object Login : Screen("login")

    /** Pantalla de registro */
    object SignUp : Screen("sign_up")

    /** Pantalla de recuperar contraseña */
    object ForgotPassword : Screen("forgot_password")

    /** Pantalla principal (Home) */
    object Home : Screen("home")

    /** Pantalla principal del calendario */
    object Calendar : Screen("calendar")

    /** Pantalla de detalles de una tarea — recibe {taskId} como argumento */
    object TaskDetails : Screen("task_details/{taskId}") {
        fun createRoute(taskId: Int): String = "task_details/$taskId"
    }

    /** Pantalla de perfil del usuario */
    object Profile : Screen("profile")

    /** Pantalla Acerca de nosotros */
    object AboutUs : Screen("about_us")
}

