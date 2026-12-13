package com.example.restoranapp.ui.screen

import androidx.compose.foundation.BorderStroke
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
import com.example.restoranapp.data.model.Menu
import com.example.restoranapp.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PesanScreen(
    orderViewModel: OrderViewModel,
    onNavigateToMenu: () -> Unit,
    onOrderSuccess: () -> Unit
) {
    val cartItems by orderViewModel.cartItems.collectAsState()
    val noMeja by orderViewModel.noMeja.collectAsState()
    val cartTotal = orderViewModel.cartTotal
    val isLoading by orderViewModel.isLoading.collectAsState()
    val errorMessage by orderViewModel.errorMessage.collectAsState()

    var itemToRemoveFromCart by remember { mutableStateOf<Menu?>(null) }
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
                text = "PESAN",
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

        // Table Number Banner (Yellow)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(Color(0xFFFFD700))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MEJA",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = noMeja,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Row {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF212121))
                            .clickable {
                                val currentNum = noMeja.removePrefix("01").toIntOrNull() ?: noMeja.toIntOrNull() ?: 5
                                if (currentNum > 1) {
                                    val nextNum = currentNum - 1
                                    orderViewModel.setNoMeja("01$nextNum")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "–", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF212121))
                            .clickable {
                                val currentNum = noMeja.removePrefix("01").toIntOrNull() ?: noMeja.toIntOrNull() ?: 5
                                val nextNum = currentNum + 1
                                orderViewModel.setNoMeja("01$nextNum")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "+", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Error Banner if order fails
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

        // Cart Items List
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Keranjang pesanan masih kosong",
                        color = Color.DarkGray,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onNavigateToMenu,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF212121),
                            contentColor = Color.White
                        )
                    ) {
                        Text("+ TAMBAH MENU", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(cartItems) { (menu, qty) ->
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = menu.kodeMakanan ?: "",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF333333)
                            )
                            Text(
                                text = menu.namaMakanan ?: "",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // High-contrast quantity controls (- / qty / +)
                            Surface(
                                color = Color.LightGray.copy(alpha = 0.4f),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFF212121))
                                            .clickable {
                                                if (qty == 1) {
                                                    itemToRemoveFromCart = menu
                                                } else {
                                                    orderViewModel.updateQuantity(menu, qty - 1)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "–", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = qty.toString(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.Black,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFF212121))
                                            .clickable {
                                                orderViewModel.addToCart(menu, 1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "+", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Text(
                                text = "Rp${numberFormat.format((menu.hargaRupiah ?: 0) * qty)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.Black
                            )
                        }
                    }
                }

                item {
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                    TextButton(
                        onClick = onNavigateToMenu,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "+ Tambah dari menu",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = Color.Black, thickness = 1.dp)
                }
            }

            // Total Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOTAL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF666666)
                )
                Text(
                    text = "Rp${numberFormat.format(cartTotal)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color.Black
                )
            }

            // Submit Button (Kirim Pesanan) - Disables on loading to prevent double submit
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isLoading) Color.Gray else Color(0xFF212121))
                    .clickable(enabled = !isLoading && cartItems.isNotEmpty()) {
                        orderViewModel.createOrder {
                            onOrderSuccess()
                        }
                    }
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "MENGIRIM PESANAN...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        Text(
                            text = "KIRIM PESANAN",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "→",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                }
            }
        }
    }

    // Dialog: Remove item confirmation
    if (itemToRemoveFromCart != null) {
        val targetMenu = itemToRemoveFromCart!!
        AlertDialog(
            onDismissRequest = { itemToRemoveFromCart = null },
            title = { Text("Hapus dari Keranjang", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = { Text("Apakah Anda yakin ingin menghapus '${targetMenu.namaMakanan}' dari keranjang pesanan?", color = Color.Black) },
            confirmButton = {
                TextButton(
                    onClick = {
                        orderViewModel.removeFromCart(targetMenu)
                        itemToRemoveFromCart = null
                    }
                ) {
                    Text("HAPUS", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToRemoveFromCart = null }) {
                    Text("BATAL", color = Color.DarkGray)
                }
            }
        )
    }
}
