package com.example.myproject.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myproject.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightListScreen(
    navController: NavController,
    originArg: String,
    destArg: String,
    dateArg: String,
    passengersArg: String,
    viewModel: FlightViewModel = hiltViewModel()
) {
    val flights by viewModel.flights.collectAsState()

    LaunchedEffect(originArg, destArg, dateArg, passengersArg) {
        viewModel.searchFlights(originArg, destArg, dateArg, passengersArg)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kết quả tìm kiếm", style = MaterialTheme.typography.titleMedium)

                        // Hiển thị thông tin tóm tắt ở dưới tiêu đề
                        val subTitle = StringBuilder()
                        val displayOrigin = if(originArg.isBlank()) "Tất cả" else originArg
                        val displayDest = if(destArg.isBlank()) "Tất cả" else destArg

                        subTitle.append("$displayOrigin ➝ $displayDest")
                        if(dateArg.isNotBlank()) subTitle.append(" | $dateArg")
                        subTitle.append(" | $passengersArg khách")

                        Text(
                            text = subTitle.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF5F5F5))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F5F5))
        ) {
            // Logic hiển thị: Nếu danh sách rỗng -> Báo lỗi. Nếu có -> Hiện List
            if (flights.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Không tìm thấy chuyến bay nào!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Hãy thử thay đổi ngày hoặc địa điểm", color = Color.LightGray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(flights) { flight ->
                        // Gọi FlightItem (Component này đã tạo ở các bài trước)
                        FlightItem(
                            flight = flight,
                            onClick = {
                                // Chuyển sang màn hình chi tiết kèm ID
                                navController.navigate(Screen.FlightDetail.createRoute(flight.id))
                            }
                        )
                    }
                }
            }
        }
    }
}