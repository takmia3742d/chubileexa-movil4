package com.example.chumbil_exam5.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chumbil_exam5.model.Event
import com.example.chumbil_exam5.ui.screens.*
import com.example.chumbil_exam5.viewmodel.EventViewModel

@Composable
fun AppNavigation(viewModel: EventViewModel) {
    val navController = rememberNavController()
    val isLoggedIn = viewModel.isLoggedIn.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn.value) "home" else "login"
    ) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToCreateEvent = {
                    navController.navigate("create_event")
                },
                onNavigateToEditEvent = { event ->
                    navController.navigate("edit_event/${event.id}")
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable("create_event") {
            EventFormScreen(
                viewModel = viewModel,
                eventToEdit = null,
                onEventSaved = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            "edit_event/{eventId}",
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
            val events = viewModel.events.collectAsState().value
            val eventToEdit = events.find { it.id == eventId }

            if (eventToEdit != null) {
                EventFormScreen(
                    viewModel = viewModel,
                    eventToEdit = eventToEdit,
                    onEventSaved = {
                        navController.popBackStack()
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}