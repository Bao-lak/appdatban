package com.example.appdatban.presentation.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appdatban.presentation.navigation.Routes

private data class AdminTab(
	val route: String,
	val label: String,
	val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun AdminShell(
	onLogout: () -> Unit
) {
	val navController = rememberNavController()
	val backStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = backStackEntry?.destination?.route ?: Routes.ADMIN_BOOKINGS

	val tabs = listOf(
		AdminTab(Routes.ADMIN_BOOKINGS, "Duyệt đơn", Icons.AutoMirrored.Filled.List),
		AdminTab(Routes.ADMIN_RESTAURANTS, "Nhà hàng", Icons.Filled.Place),
		AdminTab("admin_settings", "Cài đặt", Icons.Filled.Settings)
	)

	Scaffold(
		bottomBar = {
			NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
				tabs.forEach { tab ->
					NavigationBarItem(
						selected = currentRoute == tab.route,
						onClick = {
							if (currentRoute != tab.route) {
								navController.navigate(tab.route) {
												popUpTo(Routes.ADMIN_BOOKINGS)
									launchSingleTop = true
								}
							}
						},
						icon = { Icon(tab.icon, contentDescription = tab.label) },
						label = { Text(tab.label) },
						colors = NavigationBarItemDefaults.colors(
							selectedIconColor = Color(0xFFB85B2A),
							selectedTextColor = Color(0xFFB85B2A),
							indicatorColor = Color(0xFFFFE7D6)
						)
					)
				}
			}
		}
	) { padding ->
		NavHost(
			navController = navController,
			startDestination = Routes.ADMIN_BOOKINGS,
			modifier = Modifier.padding(padding)
		) {
			composable(Routes.ADMIN_BOOKINGS) {
				AdminBookingsScreen(
				)
			}
			composable(Routes.ADMIN_RESTAURANTS) {
				AdminRestaurantsScreen(
					onAddRestaurant = { navController.navigate(Routes.ADMIN_ADD_RESTAURANT) }
				)
			}
			composable("admin_settings") {
				AdminSettingsScreen(onLogout = onLogout)
			}
			composable(Routes.ADMIN_ADD_RESTAURANT) {
				AdminAddRestaurantScreen(
					onBack = { navController.popBackStack() },
					onSuccess = { navController.popBackStack() }
				)
			}
		}
	}
}


