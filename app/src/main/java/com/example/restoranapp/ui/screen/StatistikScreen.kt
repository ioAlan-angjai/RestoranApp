package com.example.restoranapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.restoranapp.utils.DateUtils
import com.example.restoranapp.viewmodel.StatisticsViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatistikScreen(
    statisticsViewModel: StatisticsViewModel
) {
    val totalPesanan = statisticsViewModel.totalPesananHarian
    val countBaru = statisticsViewModel.countBaru
    val countDiproses = statisticsViewModel.countDiproses
    val countSelesai = statisticsViewModel.countSelesai
    val countDibatalkan = statisticsViewModel.countDibatalkan
    val nilaiSelesai = statisticsViewModel.nilaiPesananSelesai
    val selectedDateString by statisticsViewModel.selectedDateString.collectAsState()
    val isLoading by statisticsViewModel.isLoading.collectAsState()

    val numberFormat = NumberFormat.getInstance(Locale("id", "ID"))

    // Generate recent 7 days leading to selected date or reference dates in 2026
    val daysList = remember(selectedDateString) {
        DateUtils.getRecentDaysWib(count = 7, referenceDateString = selectedDateString.ifEmpty { "2026-12-03" })
    }

    var showDatePickerDialog by remember { mutableStateOf(false) }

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
                text = "STATISTIK",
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

        // Date Bar (Day Chips)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(daysList) { dayItem ->
                val isSelected = dayItem.dateString == selectedDateString
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(56.dp)
                        .background(if (isSelected) Color(0xFF212121) else Color(0xFFE0E0E0))
                        .clickable {
                            statisticsViewModel.setSelectedDate(dayItem.dateString)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = dayItem.dayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.DarkGray
                        )
                        Text(
                            text = dayItem.dayNum,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.DarkGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Row (Pick Date / Tampilkan)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { showDatePickerDialog = true }) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "PILIH TANGGAL LAIN", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { statisticsViewModel.loadStatistics() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF212121))
            ) {
                Text(text = "TAMPILKAN", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2235EE))
            }
        } else {
            // Total Harian Blue Card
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
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "TOTAL HARIAN",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = totalPesanan.toString(),
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PESANAN",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }
                    }
                    Surface(
                        color = Color.White,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = selectedDateString,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status Breakdown Rows
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                StatusRow("BARU", countBaru, totalPesanan, Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                StatusRow("DIPROSES", countDiproses, totalPesanan, Color(0xFF2235EE))
                Spacer(modifier = Modifier.height(8.dp))
                StatusRow("SELESAI", countSelesai, totalPesanan, Color(0xFFFFD700))
                Spacer(modifier = Modifier.height(8.dp))
                StatusRow("DIBATALKAN", countDibatalkan, totalPesanan, Color(0xFFB71C1C))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nilai Pesanan Selesai Yellow Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(Color(0xFFFFD700))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "NILAI PESANAN SELESAI",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rp${numberFormat.format(nilaiSelesai)}",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            // Info when no transactions
            if (totalPesanan == 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada transaksi pada tanggal ini ($selectedDateString)",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    // Material 3 Date Picker Dialog
    if (showDatePickerDialog) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
                            cal.timeInMillis = selectedMillis
                            val formatted = String.format(
                                Locale.US,
                                "%04d-%02d-%02d",
                                cal.get(java.util.Calendar.YEAR),
                                cal.get(java.util.Calendar.MONTH) + 1,
                                cal.get(java.util.Calendar.DAY_OF_MONTH)
                            )
                            statisticsViewModel.setSelectedDate(formatted)
                        }
                        showDatePickerDialog = false
                    }
                ) {
                    Text("PILIH", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("BATAL", color = Color.Gray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun StatusRow(label: String, count: Int, total: Int, barColor: Color) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(140.dp)) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(barColor, shape = MaterialTheme.shapes.small)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }

            // Mini progress bar representation based on fraction of total
            val fraction = if (total > 0) (count.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(12.dp)
                    .background(Color.LightGray.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .background(barColor)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = count.toString(),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Black
            )
        }
    }
}
