package com.sanyaa.live.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.*
import androidx.navigation.NavType
import androidx.navigation.compose.*
import com.sanyaa.live.ui.screens.*
import com.sanyaa.live.ui.theme.RosePrimary
import androidx.compose.ui.graphics.Color

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Live : Screen("live")
    object Wishlist : Screen("wishlist")
    object Profile : Screen("profile")
    object ProductDetail : Screen("product/{productId}") {
        fun createRoute(productId: String) = "product/$productId"
    }
    object Cart : Screen("cart")
    object Payment : Screen("payment")
    object OrderSuccess : Screen("order_success")
}

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home.route, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Live.route, "Live", Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    BottomNavItem(Screen.Wishlist.route, "Wishlist", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    BottomNavItem(Screen.Profile.route, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
)

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun SanyaaNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                bottomNavItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RosePrimary,
                            selectedTextColor = RosePrimary,
                            indicatorColor = RosePrimary.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
        NavHost(navController = navController, startDestination = Screen.Home.route) {

            composable(Screen.Home.route) {
                HomeScreen(
                    onProductClick = { navController.navigate(Screen.ProductDetail.createRoute(it)) },
                    onLiveClick = { navController.navigate(Screen.Live.route) },
                    onCartClick = { navController.navigate(Screen.Cart.route) },
                    onSearchClick = {}
                )
            }

            composable(Screen.Live.route) {
                LiveScreen(
                    onBack = { navController.popBackStack() },
                    onProductClick = { navController.navigate(Screen.ProductDetail.createRoute(it)) }
                )
            }

            composable(Screen.Wishlist.route) {
                WishlistScreen(
                    onProductClick = { navController.navigate(Screen.ProductDetail.createRoute(it)) }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen()
            }

            composable(
                route = Screen.ProductDetail.route,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) {
                ProductDetailScreen(
                    productId = it.arguments?.getString("productId") ?: "",
                    onBack = { navController.popBackStack() },
                    onBuyNow = { navController.navigate(Screen.Cart.route) }
                )
            }

            composable(Screen.Cart.route) {
                CartScreen(
                    onBack = { navController.popBackStack() },
                    onCheckout = { navController.navigate(Screen.Payment.route) }
                )
            }

            composable(Screen.Payment.route) {
                PaymentScreen(
                    onBack = { navController.popBackStack() },
                    onSuccess = {
                        navController.navigate(Screen.OrderSuccess.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }

            composable(Screen.OrderSuccess.route) {
                OrderSuccessScreen(
                    onGoHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }
        }
        }
    }
}
