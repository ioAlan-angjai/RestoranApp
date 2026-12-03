package com.example.restoranapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Enum rute navigasi tab utama aplikasi.
 */
enum class ScreenTab(val title: String, val route: String) {
    MENU("MENU", "menu"),
    PESAN("PESAN", "pesan"),
    RIWAYAT("RIWAYAT", "riwayat"),
    STATISTIK("STATISTIK", "statistik")
}

/**
 * Komponen Bar Navigasi Bawah sesuai panduan Google Stitch.
 */
@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onTabSelected: (ScreenTab) -> Unit
) {
    val tabs = listOf(ScreenTab.MENU, ScreenTab.PESAN, ScreenTab.RIWAYAT, ScreenTab.STATISTIK)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Color(0xFF2B2B2B)),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { tab ->
            val isSelected = currentRoute == tab.route
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (isSelected) Color(0xFFFFD700) else Color(0xFF2B2B2B))
                    .clickable { onTabSelected(tab) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.title,
                    color = if (isSelected) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
