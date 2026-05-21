  package com.example.appdatban.presentation.navigation

  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.foundation.layout.padding
  import androidx.compose.material.icons.Icons
  import androidx.compose.material.icons.filled.CalendarMonth
  import androidx.compose.material.icons.filled.Favorite
  import androidx.compose.material.icons.filled.Home
  import androidx.compose.material.icons.filled.Person
  import androidx.compose.material3.CircularProgressIndicator
  import androidx.compose.material3.Icon
  import androidx.compose.material3.NavigationBar
  import androidx.compose.material3.NavigationBarItem
  import androidx.compose.material3.NavigationBarItemDefaults
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.getValue
  import androidx.compose.ui.Alignment
  import androidx.compose.ui.Modifier
  import androidx.compose.ui.graphics.Color
  import androidx.compose.ui.unit.dp
  import androidx.hilt.navigation.compose.hiltViewModel
  import androidx.lifecycle.compose.collectAsStateWithLifecycle
  import androidx.navigation.NavType
  import androidx.navigation.compose.NavHost
  import androidx.navigation.compose.composable
  import androidx.navigation.compose.currentBackStackEntryAsState
  import androidx.navigation.compose.rememberNavController
  import androidx.navigation.navArgument
  import com.example.appdatban.data.local.UserSession
  import com.example.appdatban.presentation.admin.AdminAddRestaurantScreen
  import com.example.appdatban.presentation.admin.AdminBookingsScreen
  import com.example.appdatban.presentation.admin.AdminHomeScreen
  import com.example.appdatban.presentation.admin.AdminRestaurantsScreen
    import com.example.appdatban.presentation.admin.AdminShell
  import com.example.appdatban.presentation.auth.AuthViewModel
  import com.example.appdatban.presentation.auth.LoginScreen
  import com.example.appdatban.presentation.auth.RegisterScreen
  import com.example.appdatban.presentation.auth.SessionState
  import com.example.appdatban.presentation.booking.BookingScreen
  import com.example.appdatban.presentation.detail.RestaurantDetailScreen
  import com.example.appdatban.presentation.favorites.FavoritesScreen
  import com.example.appdatban.presentation.favorites.FavoritesViewModel
  import com.example.appdatban.presentation.history.BookingHistoryScreen
  import com.example.appdatban.presentation.home.HomeScreen
  import com.example.appdatban.presentation.profile.ProfileScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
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
            AppNavGraph(
                startDestination = start,
                authViewModel = authViewModel,
                session = (s as? SessionState.Authenticated)?.session
            )
        }
    }
}

@Composable
private fun AppNavGraph(
    startDestination: String,
    authViewModel: AuthViewModel,
    session: UserSession?
) {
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
            UserShell(
                initialRoute = Routes.HOME,
                session = session,
                onRestaurantClick = { restaurant -> navController.navigate(Routes.detail(restaurant.id)) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.FAVORITES) {
            UserShell(
                initialRoute = Routes.FAVORITES,
                session = session,
                onRestaurantClick = { restaurant -> navController.navigate(Routes.detail(restaurant.id)) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.FAVORITES) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HISTORY) {
            UserShell(
                initialRoute = Routes.HISTORY,
                session = session,
                onRestaurantClick = { restaurant -> navController.navigate(Routes.detail(restaurant.id)) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HISTORY) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.PROFILE) {
            UserShell(
                initialRoute = Routes.PROFILE,
                session = session,
                onRestaurantClick = { restaurant -> navController.navigate(Routes.detail(restaurant.id)) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.PROFILE) { inclusive = true }
                    }
                }
            )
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
                    navController.navigate(Routes.HISTORY) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onGoHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateHome = {
                    navController.navigate(Routes.HOME) {
                        launchSingleTop = true
                    }
                },
                onNavigateFavorites = {
                    navController.navigate(Routes.FAVORITES) {
                        launchSingleTop = true
                    }
                },
                onNavigateHistory = {
                    navController.navigate(Routes.HISTORY) {
                        launchSingleTop = true
                    }
                },
                onNavigateProfile = {
                    navController.navigate(Routes.PROFILE) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.ADMIN_HOME) {
            AdminShell(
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

@Composable
private fun UserShell(
    initialRoute: String,
    session: UserSession?,
    onRestaurantClick: (com.example.appdatban.data.model.Restaurant) -> Unit,
    onLogout: () -> Unit
) {
    val shellNavController = rememberNavController()
    val favVm: FavoritesViewModel = hiltViewModel()
    val favorites by favVm.favorites.collectAsStateWithLifecycle()
    val backStackEntry by shellNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: initialRoute

    val tabs = listOf(
        BottomTab(Routes.HOME, "Trang chủ", Icons.Filled.Home),
        BottomTab(Routes.FAVORITES, "Yêu thích", Icons.Filled.Favorite),
        BottomTab(Routes.HISTORY, "Đặt bàn", Icons.Filled.CalendarMonth),
        BottomTab(Routes.PROFILE, "Cá nhân", Icons.Filled.Person)
    )

    androidx.compose.material3.Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                shellNavController.navigate(tab.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { androidx.compose.material3.Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFF6A00),
                            selectedTextColor = Color(0xFFFF6A00),
                            indicatorColor = Color(0xFFFFE7D6)
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = shellNavController,
            startDestination = initialRoute,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onRestaurantClick = onRestaurantClick,
                    onHistoryClick = { shellNavController.navigate(Routes.HISTORY) },
                    onLogout = onLogout,
                    onToggleFavorite = { favVm.toggle(it) },
                    favorites = favorites
                )
            }

            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    onRestaurantClick = onRestaurantClick
                )
            }

            composable(Routes.HISTORY) {
                BookingHistoryScreen(onBack = null)
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    session = session,
                    onLogout = onLogout,
                    onOpenHistory = {
                        shellNavController.navigate(Routes.HISTORY) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
