package com.example.restoranapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.restoranapp.ui.components.BottomNavigationBar
import com.example.restoranapp.ui.components.ScreenTab
import com.example.restoranapp.ui.screen.DetailPesananScreen
import com.example.restoranapp.ui.screen.MenuScreen
import com.example.restoranapp.ui.screen.PesanScreen
import com.example.restoranapp.ui.screen.RiwayatScreen
import com.example.restoranapp.ui.screen.StatistikScreen
import com.example.restoranapp.ui.theme.RestoranAppTheme
import com.example.restoranapp.viewmodel.MenuViewModel
import com.example.restoranapp.viewmodel.OrderViewModel
import com.example.restoranapp.viewmodel.StatisticsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RestoranAppTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ScreenTab.MENU.route

    val menuViewModel: MenuViewModel = viewModel()
    val orderViewModel: OrderViewModel = viewModel()
    val statisticsViewModel: StatisticsViewModel = viewModel()

    val showBottomBar = currentRoute in listOf(
        ScreenTab.MENU.route,
        ScreenTab.PESAN.route,
        ScreenTab.RIWAYAT.route,
        ScreenTab.STATISTIK.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onTabSelected = { tab ->
                        if (currentRoute != tab.route) {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ScreenTab.MENU.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ScreenTab.MENU.route) {
                MenuScreen(
                    menuViewModel = menuViewModel,
                    orderViewModel = orderViewModel,
                    onNavigateToPesan = {
                        navController.navigate(ScreenTab.PESAN.route)
                    }
                )
            }
            composable(ScreenTab.PESAN.route) {
                PesanScreen(
                    orderViewModel = orderViewModel,
                    onNavigateToMenu = {
                        navController.navigate(ScreenTab.MENU.route)
                    },
                    onOrderSuccess = {
                        navController.navigate(ScreenTab.RIWAYAT.route)
                    }
                )
            }
            composable(ScreenTab.RIWAYAT.route) {
                RiwayatScreen(
                    orderViewModel = orderViewModel,
                    onNavigateToDetail = { id ->
                        navController.navigate("detail/$id")
                    }
                )
            }
            composable(
                route = "detail/{orderId}",
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: "128"
                DetailPesananScreen(
                    orderId = orderId,
                    orderViewModel = orderViewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
            composable(ScreenTab.STATISTIK.route) {
                StatistikScreen(
                    statisticsViewModel = statisticsViewModel
                )
            }
        }
    }
}
