package com.example.restoranapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun DetailPesananScreen(
    orderId: String,
    orderViewModel: OrderViewModel,
    onBack: () -> Unit
) {
    val selectedOrder by orderViewModel.selectedOrder.collectAsState()
    val isLoading by orderViewModel.isLoading.collectAsState()
    val errorMessage by orderViewModel.errorMessage.collectAsState()
    val numberFormat = NumberFormat.getInstance(Locale("id", "ID"))

    LaunchedEffect(orderId) {
        orderViewModel.fetchOrderDetail(orderId)
    }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DETAIL PESANAN",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Profile",
                tint = Color(0xFF0033FF),
                modifier = Modifier.size(32.dp)
            )
        }

        // Subheader banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF212121))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UPDATE STATUS PESANAN",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "#$orderId",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Error Banner if action fails
        if (errorMessage != null) {
            Surface(
                color = Color(0xFFFFEBEE),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, Color(0xFFC62828))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFB71C1C),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { orderViewModel.clearError() }) {
                        Text("TUTUP", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isLoading && selectedOrder == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2235EE))
            }
        } else {
            // Yellow Banner for Order Info
            val order = selectedOrder
            val idPesananText = order?.idPesanan ?: orderId
            val statusRaw = (order?.status ?: "baru").lowercase()
            val statusText = statusRaw.uppercase()
            val noMejaText = order?.noMeja ?: "05"
            val waktuText = DateUtils.formatToWibTime(order?.dibuatPada).ifEmpty { "13:42 WIB" }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFD700))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#$idPesananText",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.Black
                        )
                        Surface(
                            color = Color.Black,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "• $statusText",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "MEJA $noMejaText",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PESANAN MASUK",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                        Text(
                            text = waktuText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                    }
                }
            }

            // Items Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "ITEM", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF424242))
                Row {
                    Text(text = "HARGA", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF424242), modifier = Modifier.width(80.dp))
                    Text(text = "SUBTOTAL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF424242))
                }
            }
            HorizontalDivider(color = Color.Black)

            // Items List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(order?.items ?: emptyList()) { item ->
                    val jumlahItem = item.jumlah ?: 0
                    val namaMakananItem = item.namaMakanan ?: ""
                    val hargaSatuanItem = item.hargaSatuan ?: 0
                    val subtotalItem = item.subtotal ?: (hargaSatuanItem * jumlahItem)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${jumlahItem}× $namaMakananItem",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Rp${numberFormat.format(hargaSatuanItem)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF333333), // High contrast dark gray
                                modifier = Modifier.width(80.dp)
                            )
                            Text(
                                text = "Rp${numberFormat.format(subtotalItem)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "TOTAL", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF555555))
                        Text(
                            text = "Rp${numberFormat.format(order?.totalHarga ?: 0)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Dynamic Action Buttons based on order status
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                when (statusRaw) {
                    "baru" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                onClick = {
                                    orderViewModel.updateOrderStatus(orderId, "diproses") {
                                        orderViewModel.fetchOrderDetail(orderId)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2235EE),
                                    contentColor = Color.White
                                ),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(text = "PROSES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    orderViewModel.updateOrderStatus(orderId, "dibatalkan") {
                                        orderViewModel.fetchOrderDetail(orderId)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFFB71C1C)
                                ),
                                border = BorderStroke(1.dp, Color(0xFFB71C1C)),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(text = "BATALKAN", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }

                    "diproses", "proses" -> {
                        Button(
                            onClick = {
                                orderViewModel.updateOrderStatus(orderId, "selesai") {
                                    orderViewModel.fetchOrderDetail(orderId)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E7D32),
                                contentColor = Color.White
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(text = "SELESAI PESANAN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }

                    "selesai", "siap" -> {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, Color(0xFF2E7D32))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "PESANAN TELAH SELESAI", color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }

                    "dibatalkan" -> {
                        Surface(
                            color = Color(0xFFFFEBEE),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, Color(0xFFC62828))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "PESANAN TELAH DIBATALKAN", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }

                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                onClick = {
                                    orderViewModel.updateOrderStatus(orderId, "diproses") {
                                        orderViewModel.fetchOrderDetail(orderId)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2235EE),
                                    contentColor = Color.White
                                ),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(text = "PROSES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    orderViewModel.updateOrderStatus(orderId, "dibatalkan") {
                                        orderViewModel.fetchOrderDetail(orderId)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFFB71C1C)
                                ),
                                border = BorderStroke(1.dp, Color(0xFFB71C1C)),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(text = "BATALKAN", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
