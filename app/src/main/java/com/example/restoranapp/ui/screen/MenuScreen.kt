package com.example.restoranapp.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.restoranapp.data.model.Menu
import com.example.restoranapp.viewmodel.MenuViewModel
import com.example.restoranapp.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MenuScreen(
    menuViewModel: MenuViewModel,
    orderViewModel: OrderViewModel,
    onNavigateToPesan: () -> Unit
) {
    val menuList by menuViewModel.menuList.collectAsState()
    val cartItems by orderViewModel.cartItems.collectAsState()
    val cartItemCount = orderViewModel.cartItemCount
    val cartTotal = orderViewModel.cartTotal
    val isMenuLoading by menuViewModel.isLoading.collectAsState()
    val menuError by menuViewModel.errorMessage.collectAsState()
    val menuSuccess by menuViewModel.successMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var isManageMode by remember { mutableStateOf(false) }

    // Dialog States
    var showAddDialog by remember { mutableStateOf(false) }
    var menuToEdit by remember { mutableStateOf<Menu?>(null) }
    var menuToDelete by remember { mutableStateOf<Menu?>(null) }
    var itemToRemoveFromCart by remember { mutableStateOf<Menu?>(null) }

    val numberFormat = NumberFormat.getInstance(Locale("id", "ID"))

    val filteredMenu = menuList.filter {
        (it.namaMakanan ?: "").contains(searchQuery, ignoreCase = true) ||
                (it.kodeMakanan ?: "").contains(searchQuery, ignoreCase = true)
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
            Text(
                text = if (isManageMode) "MASTER MENU" else "MENU",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { isManageMode = !isManageMode }) {
                    Icon(
                        imageVector = if (isManageMode) Icons.Default.Search else Icons.Default.Edit,
                        contentDescription = "Toggle Manage Mode",
                        tint = Color(0xFF0033FF)
                    )
                }
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Profile",
                    tint = Color(0xFF0033FF),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Blue Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(Color(0xFF2235EE))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isManageMode) "KELOLA MENU" else "MENU",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (isManageMode) "Mode Pengelolaan Master Data" else "Pilih menu untuk dipesan",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xFFFFD700),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "${menuList.size} AKTIF",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Manage Mode Toggle / Add Button
        if (isManageMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF212121),
                        contentColor = Color.White
                    ),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "TAMBAH MENU BARU", color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { isManageMode = false },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    border = BorderStroke(1.dp, Color.Black)
                ) {
                    Text("MODE PESAN", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari menu...", color = Color.DarkGray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Black) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Black,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Error Banner if CRUD error
        if (menuError != null) {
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
                        text = menuError ?: "",
                        color = Color(0xFFB71C1C),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { menuViewModel.clearError() }) {
                        Text("TUTUP", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Success Banner
        if (menuSuccess != null) {
            Surface(
                color = Color(0xFFE8F5E9),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, Color(0xFF2E7D32))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = menuSuccess ?: "",
                        color = Color(0xFF1B5E20),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { menuViewModel.clearSuccess() }) {
                        Text("TUTUP", color = Color(0xFF1B5E20), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isMenuLoading && menuList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2235EE))
            }
        } else {
            // Menu List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(filteredMenu) { menu ->
                    val kode = menu.kodeMakanan ?: ""
                    val cartPair = cartItems.find { (it.first.kodeMakanan ?: "") == kode }
                    val qtyInCart = cartPair?.second ?: 0

                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(
                                text = kode,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF333333),
                                modifier = Modifier.width(48.dp)
                            )
                            Text(
                                text = menu.namaMakanan ?: "",
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Rp${numberFormat.format(menu.hargaRupiah ?: 0)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(end = 12.dp)
                            )

                            if (isManageMode) {
                                // Edit & Delete Actions for Master Menu
                                IconButton(onClick = { menuToEdit = menu }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Menu", tint = Color(0xFF2235EE))
                                }
                                IconButton(onClick = { menuToDelete = menu }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus Menu", tint = Color(0xFFB71C1C))
                                }
                            } else {
                                // Cart controls (+ / -) for Order Mode
                                if (qtyInCart > 0) {
                                    Surface(
                                        color = Color.LightGray.copy(alpha = 0.5f),
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .background(Color(0xFF212121))
                                                    .clickable {
                                                        if (qtyInCart == 1) {
                                                            itemToRemoveFromCart = menu
                                                        } else {
                                                            orderViewModel.updateQuantity(menu, qtyInCart - 1)
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = "–", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text(
                                                text = qtyInCart.toString(),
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
                                } else {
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
                        }
                    }
                }
            }
        }

        // Bottom Cart Summary Bar (if cart has items and not in manage mode)
        if (cartItemCount > 0 && !isManageMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFD700))
                    .clickable { onNavigateToPesan() }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$cartItemCount ITEM • Rp${numberFormat.format(cartTotal)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "→ LANJUT",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }

    // Dialog: Remove item from cart confirmation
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

    // Dialog: Tambah Menu Baru
    if (showAddDialog) {
        var inputKode by remember { mutableStateOf("") }
        var inputNama by remember { mutableStateOf("") }
        var inputHarga by remember { mutableStateOf("") }
        var validationError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Menu Baru", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                Column {
                    if (validationError != null) {
                        Text(text = validationError!!, color = Color.Red, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    OutlinedTextField(
                        value = inputKode,
                        onValueChange = { inputKode = it.uppercase() },
                        label = { Text("Kode Makanan (contoh: M06)", color = Color.DarkGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputNama,
                        onValueChange = { inputNama = it },
                        label = { Text("Nama Makanan", color = Color.DarkGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputHarga,
                        onValueChange = { inputHarga = it },
                        label = { Text("Harga (Rp)", color = Color.DarkGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hargaInt = inputHarga.toIntOrNull()
                        if (inputKode.isBlank()) {
                            validationError = "Kode makanan tidak boleh kosong"
                        } else if (inputNama.isBlank()) {
                            validationError = "Nama makanan tidak boleh kosong"
                        } else if (hargaInt == null || hargaInt <= 0) {
                            validationError = "Harga harus berupa angka lebih dari 0"
                        } else {
                            validationError = null
                            menuViewModel.createMenu(inputKode, inputNama, hargaInt) { success ->
                                if (success) showAddDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF212121),
                        contentColor = Color.White
                    )
                ) {
                    Text("SIMPAN", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("BATAL", color = Color.DarkGray)
                }
            }
        )
    }

    // Dialog: Edit Menu
    if (menuToEdit != null) {
        val target = menuToEdit!!
        var inputNama by remember { mutableStateOf(target.namaMakanan ?: "") }
        var inputHarga by remember { mutableStateOf((target.hargaRupiah ?: 0).toString()) }
        var validationError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { menuToEdit = null },
            title = { Text("Edit Menu ${target.kodeMakanan}", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                Column {
                    if (validationError != null) {
                        Text(text = validationError!!, color = Color.Red, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    OutlinedTextField(
                        value = target.kodeMakanan ?: "",
                        onValueChange = {},
                        enabled = false,
                        label = { Text("Kode Makanan (Tetap)", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = Color.DarkGray,
                            disabledBorderColor = Color.Gray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputNama,
                        onValueChange = { inputNama = it },
                        label = { Text("Nama Makanan", color = Color.DarkGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputHarga,
                        onValueChange = { inputHarga = it },
                        label = { Text("Harga (Rp)", color = Color.DarkGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hargaInt = inputHarga.toIntOrNull()
                        if (inputNama.isBlank()) {
                            validationError = "Nama makanan tidak boleh kosong"
                        } else if (hargaInt == null || hargaInt <= 0) {
                            validationError = "Harga harus berupa angka lebih dari 0"
                        } else {
                            validationError = null
                            menuViewModel.updateMenu(target.kodeMakanan ?: "", inputNama, hargaInt) { success ->
                                if (success) menuToEdit = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF212121),
                        contentColor = Color.White
                    )
                ) {
                    Text("SIMPAN", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { menuToEdit = null }) {
                    Text("BATAL", color = Color.DarkGray)
                }
            }
        )
    }

    // Dialog: Hapus Menu Confirmation
    if (menuToDelete != null) {
        val target = menuToDelete!!
        AlertDialog(
            onDismissRequest = { menuToDelete = null },
            title = { Text("Konfirmasi Hapus Menu", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = { Text("Apakah Anda yakin ingin menghapus menu '${target.namaMakanan}' (${target.kodeMakanan})?", color = Color.Black) },
            confirmButton = {
                Button(
                    onClick = {
                        menuViewModel.deleteMenu(target.kodeMakanan ?: "") { success ->
                            if (success) menuToDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB71C1C),
                        contentColor = Color.White
                    )
                ) {
                    Text("HAPUS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { menuToDelete = null }) {
                    Text("BATAL", color = Color.DarkGray)
                }
            }
        )
    }
}
