 package com.example.appdatban.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appdatban.presentation.admin.AdminAddRestaurantScreen
import com.example.appdatban.presentation.admin.AdminBookingsScreen
import com.example.appdatban.presentation.admin.AdminHomeScreen
import com.example.appdatban.presentation.admin.AdminRestaurantsScreen
import com.example.appdatban.presentation.auth.AuthViewModel
import com.example.appdatban.presentation.auth.LoginScreen
import com.example.appdatban.presentation.auth.RegisterScreen
import com.example.appdatban.presentation.auth.SessionState
import com.example.appdatban.presentation.booking.BookingScreen
import com.example.appdatban.presentation.detail.RestaurantDetailScreen
import com.example.appdatban.presentation.favorites.FavoritesScreen
import com.example.appdatban.presentation.history.BookingHistoryScreen
import com.example.appdatban.presentation.home.HomeScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail/{restaurantId}"
    const val BOOKING = "booking/{restaurantId}"
    const val HISTORY = "history"
    const val ADMIN_HOME = "admin_home"
    const val ADMIN_ADD_RESTAURANT = "admin_add_restaurant"
    const val ADMIN_RESTAURANTS = "admin_restaurants"
    const val ADMIN_BOOKINGS = "admin_bookings"

    fun detail(id: Int) = "detail/$id"
    fun booking(id: Int) = "booking/$id"
}

@Composable
fun AppNavigation() {
    val authViewModel: AuthViewModel = hiltViewModel()
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()

    when (val s = sessionState) {
        SessionState.Loading -> Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        else -> {
            val start = when {
                s is SessionState.Authenticated && s.session.isAdmin -> Routes.ADMIN_HOME
                s is SessionState.Authenticated -> Routes.HOME
                else -> Routes.LOGIN
            }
            AppNavGraph(startDestination = start, authViewModel = authViewModel)
        }
    }
}

@Composable
private fun AppNavGraph(startDestination: String, authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = { isAdmin ->
                    val target = if (isAdmin) Routes.ADMIN_HOME else Routes.HOME
                    navController.navigate(target) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Routes.REGISTER) },
                viewModel = authViewModel
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegistered = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
                viewModel = authViewModel
            )
        }

        composable(Routes.HOME) {
            // For bottom navigation we'll show HomeScreen and provide nav lambdas
            HomeScreen(
                onRestaurantClick = { restaurant -> navController.navigate(Routes.detail(restaurant.id)) },
                onHistoryClick = { navController.navigate(Routes.HISTORY) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.HOME) { inclusive = true } }
                },
                onToggleFavorite = { id -> /* handled in FavoritesViewModel via Hilt injection in real widget */ },
                favorites = emptySet()
            )
        }

        composable("favorites") {
            FavoritesScreen(
                onBack = { navController.popBackStack() },
                onRestaurantClick = { restaurant -> navController.navigate(Routes.detail(restaurant.id)) }
            )
        }

        composable("profile") {
            androidx.compose.material3.Text("Cá nhân", modifier = Modifier.fillMaxSize().padding(16.dp))
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("restaurantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("restaurantId") ?: return@composable
            RestaurantDetailScreen(
                restaurantId = id,
                onBack = { navController.popBackStack() },
                onBookClick = { rid -> navController.navigate(Routes.booking(rid)) }
            )
        }

        composable(
            route = Routes.BOOKING,
            arguments = listOf(navArgument("restaurantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("restaurantId") ?: return@composable
            BookingScreen(
                restaurantId = id,
                onBack = { navController.popBackStack() },
                onBookingSuccess = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.HISTORY) {
            BookingHistoryScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_HOME) {
            AdminHomeScreen(
                onAddRestaurant = { navController.navigate(Routes.ADMIN_ADD_RESTAURANT) },
                onManageRestaurants = { navController.navigate(Routes.ADMIN_RESTAURANTS) },
                onManageBookings = { navController.navigate(Routes.ADMIN_BOOKINGS) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN_HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ADMIN_ADD_RESTAURANT) {
            AdminAddRestaurantScreen(
                onBack = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_RESTAURANTS) {
            AdminRestaurantsScreen(
                onBack = { navController.popBackStack() },
                onAddRestaurant = { navController.navigate(Routes.ADMIN_ADD_RESTAURANT) }
            )
        }

        composable(Routes.ADMIN_BOOKINGS) {
            AdminBookingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
