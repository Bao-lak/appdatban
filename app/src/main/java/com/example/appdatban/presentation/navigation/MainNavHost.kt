package com.example.appdatban.presentation.navigation

import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appdatban.presentation.booking.BookingScreen
import com.example.appdatban.presentation.favorites.FavoritesViewModel
import com.example.appdatban.presentation.home.HomeScreen
import com.example.appdatban.presentation.detail.RestaurantDetailScreen
import com.example.appdatban.presentation.profile.ProfileScreen
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.appdatban.R

sealed class MainRoute(val route: String, val label: String) {
    object HOME : MainRoute("home_main", "Trang chủ")
    object FAVORITES : MainRoute("favorites_main", "Yêu thích")
    object BOOKING : MainRoute("booking_main", "Đặt bàn")
    object PROFILE : MainRoute("profile_main", "Cá nhân")
}

@Composable
fun MainNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = MainRoute.HOME.route) {
        composable(MainRoute.HOME.route) {
            val favVm: FavoritesViewModel = hiltViewModel()
            HomeScreen(
                onRestaurantClick = { restaurant -> navController.navigate(Routes.detail(restaurant.id)) },
                onHistoryClick = {},
                onLogout = {},
                onToggleFavorite = { id -> favVm.toggle(id) },
                favorites = favVm.favorites.value
            )
        }
        composable(MainRoute.FAVORITES.route) {
            // Placeholder - real implementation should show list from FavoritesViewModel
            androidx.compose.material3.Text("Yêu thích - danh sách", modifier = Modifier)
        }
        composable(MainRoute.BOOKING.route) {
            BookingScreen(restaurantId = 0, onBack = {}, onBookingSuccess = {})
        }
        composable(MainRoute.PROFILE.route) {
            ProfileScreen()
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("restaurantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("restaurantId") ?: return@composable
            RestaurantDetailScreen(
                restaurantId = id,
                onBack = { navController.popBackStack() },
                onBookClick = { restaurantId -> navController.navigate(Routes.booking(restaurantId)) }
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
                onBookingSuccess = { navController.popBackStack(MainRoute.HOME.route, inclusive = false) }
            )
        }
    }
}

