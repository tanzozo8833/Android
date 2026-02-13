package com.example.myproject.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myproject.presentation.navigation.Screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightDetailScreen(
    navController: NavController,
    flightId: String,
    viewModel: com.example.myproject.presentation.list.FlightViewModel = hiltViewModel()
) {
    // Lấy dữ liệu chuyến bay
    val flight by viewModel.selectedFlight.collectAsState()

    // Khi màn hình mở lên, gọi hàm lấy dữ liệu ngay
    LaunchedEffect(flightId) {
        viewModel.getFlightById(flightId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết chuyến bay") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            // Thanh đặt vé ở dưới cùng
            BottomAppBar(containerColor = Color.White, tonalElevation = 8.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Tổng cộng", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = flight?.price ?: "---",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = {
                            // Lấy ID chuyến bay hiện tại và chuyển sang màn hình Booking
                            flight?.let {
                                navController.navigate(Screen.Booking.createRoute(it.id))
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Đặt vé ngay")
                    }
                }
            }
        }
    ) { innerPadding ->
        // Nội dung chính
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            flight?.let { data ->
                // Thẻ thông tin vé
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)), // Màu xanh nhạt
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FlightTakeoff, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = data.airlineName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Ngày: ${data.date}", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Lịch trình bay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Nơi đi
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(data.departureTime, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(data.originCode, fontSize = 16.sp, color = Color.Gray)
                    }

                    // Mũi tên & Thời gian bay
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(data.duration, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("──────────", color = Color.LightGray)
                        Text("Bay thẳng", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }

                    // Nơi đến
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(data.arrivalTime, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(data.destinationCode, fontSize = 16.sp, color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                Text("Thông tin hành lý", fontWeight = FontWeight.Bold)
                Text("• 07 kg hành lý xách tay", style = MaterialTheme.typography.bodyMedium)
                Text("• 20 kg hành lý ký gửi", style = MaterialTheme.typography.bodyMedium)

            } ?: run {
                // Trường hợp loading hoặc không tìm thấy
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}