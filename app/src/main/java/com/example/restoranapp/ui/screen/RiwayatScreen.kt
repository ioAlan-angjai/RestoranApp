package com.example.restoranapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.restoranapp.utils.DateUtils
import com.example.restoranapp.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RiwayatScreen(
    orderViewModel: OrderViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val orderList by orderViewModel.orderList.collectAsState()
    val isLoading by orderViewModel.isLoading.collectAsState()
    val errorMessage by orderViewModel.errorMessage.collectAsState()
    val numberFormat = NumberFormat.getInstance(Locale("id", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RIWAYAT",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Profile",
                tint = Color(0xFF0033FF),
                modifier = Modifier.size(32.dp)
            )
        }

        // Subheader Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2B2B2B))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RIWAYAT PESANAN",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${orderList.size} TIKET",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD700)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (isLoading && orderList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2235EE))
            }
        } else if (errorMessage != null && orderList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = errorMessage ?: "Gagal memuat riwayat",
                        color = Color.Red,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { orderViewModel.fetchOrders() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF212121))
                    ) {
                        Text("COBA LAGI", color = Color.White)
                    }
                }
            }
        } else if (orderList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada riwayat pesanan",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            // Order List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(orderList) { order ->
                    val statusText = (order.status ?: "").lowercase()
                    val noMejaText = order.noMeja ?: "-"
                    val idPesananText = order.idPesanan ?: ""
                    val waktuFormatted = DateUtils.formatToWibTime(order.dibuatPada)
                        .ifEmpty { "WIB" }
                    val itemsCount = order.items?.size ?: 0
                    val totalHarga = order.totalHarga ?: 0

                    val tableColor = when (statusText) {
                        "baru" -> Color(0xFFFFD700)
                        "diproses", "proses" -> Color(0xFF2235EE)
                        "selesai", "siap" -> Color(0xFFD1C4E9)
                        "dibatalkan" -> Color(0xFFB71C1C)
                        else -> Color.Gray
                    }

                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDetail(idPesananText) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Table Number Box
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(tableColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = noMejaText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = if (statusText == "diproses" || statusText == "dibatalkan") Color.White else Color.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "#$idPesananText • $waktuFormatted",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$itemsCount item",
                                        fontSize = 14.sp,
                                        color = Color(0xFF424242), // High contrast dark gray
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    // Status Badge
                                    Surface(
                                        color = when (statusText) {
                                            "baru" -> Color(0xFFFFD700)
                                            "diproses", "proses" -> Color(0xFF2235EE)
                                            "selesai", "siap" -> Color(0xFF3F51B5)
                                            "dibatalkan" -> Color(0xFFB71C1C)
                                            else -> Color.DarkGray
                                        },
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = "• ${statusText.uppercase()}",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            color = if (statusText == "baru") Color.Black else Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Rp${numberFormat.format(totalHarga)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { orderViewModel.fetchOrders() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
                    ) {
                        Text(text = "MUAT LEBIH BANYAK", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
