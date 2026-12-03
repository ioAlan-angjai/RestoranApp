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

/**
 * Activity utama Android penyedia kontainer antarmuka Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mengaktifkan tampilan Edge-To-Edge
        enableEdgeToEdge()
        setContent {
            RestoranAppTheme {
                MainApp()
            }
        }
    }
}

/**
 * Komposable Root Pengatur Navigasi Utama dan Scaffold Aplikasi Restoran.
 */
@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ScreenTab.MENU.route

    // Instansiasi ViewModel terpusat
    val menuViewModel: MenuViewModel = viewModel()
    val orderViewModel: OrderViewModel = viewModel()
    val statisticsViewModel: StatisticsViewModel = viewModel()

    // Menentukan penampakan Bottom Navigation Bar hanya pada tab utama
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
        // NavHost pengatur perpindahan halaman/screen
        NavHost(
            navController = navController,
            startDestination = ScreenTab.MENU.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Halaman 1: Menu Makanan
            composable(ScreenTab.MENU.route) {
                MenuScreen(
                    menuViewModel = menuViewModel,
                    orderViewModel = orderViewModel,
                    onNavigateToPesan = {
                        navController.navigate(ScreenTab.PESAN.route)
                    }
                )
            }
            // Halaman 2: Pesanan Baru (Keranjang)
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
            // Halaman 3: Riwayat Pesanan
            composable(ScreenTab.RIWAYAT.route) {
                RiwayatScreen(
                    orderViewModel = orderViewModel,
                    onNavigateToDetail = { id ->
                        navController.navigate("detail/$id")
                    }
                )
            }
            // Halaman 4: Detail Pesanan berdasarkan ID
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
            // Halaman 5: Statistik Harian (WIB)
            composable(ScreenTab.STATISTIK.route) {
                StatistikScreen(
                    statisticsViewModel = statisticsViewModel
                )
            }
        }
    }
}
