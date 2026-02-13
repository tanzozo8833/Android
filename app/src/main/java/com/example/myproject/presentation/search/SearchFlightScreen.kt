package com.example.myproject.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myproject.presentation.components.DatePickerField
import com.example.myproject.presentation.components.TimePickerField
import com.example.myproject.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchFlightScreen(navController: NavController) {
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var departureDate by remember { mutableStateOf("") }
    var departureTime by remember { mutableStateOf("") }
    var passengers by remember { mutableStateOf("1") }

    Scaffold(
        containerColor = Color(0xFFF2F5F8), // Màu nền xám xanh hiện đại
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Text(
                text = "Tìm chuyến bay\ncủa bạn",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E293B) // Màu chữ đậm
                ),
                lineHeight = 40.sp
            )

            Spacer(modifier = Modifier.height(24.dp))


            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp) // Khoảng cách đều giữa các ô
                ) {
                    // Điểm đi
                    FlightInput(
                        value = origin,
                        onValueChange = { origin = it },
                        label = "Điểm đi (HAN)",
                        icon = Icons.Default.FlightTakeoff
                    )

                    // Điểm đến
                    FlightInput(
                        value = destination,
                        onValueChange = { destination = it },
                        label = "Điểm đến (SGN)",
                        icon = Icons.Default.FlightLand
                    )

                    Divider(color = Color(0xFFE2E8F0), thickness = 1.dp)


                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Ngày đi (Chiếm 60% chiều rộng)
                        Box(modifier = Modifier.weight(1.2f)) {
                            DatePickerField(
                                value = departureDate,
                                onDateSelected = { departureDate = it },
                                label = "Ngày đi"
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(modifier = Modifier.weight(0.8f)) {
                            FlightInput(
                                value = passengers,
                                onValueChange = { passengers = it },
                                label = "Khách",
                                icon = Icons.Default.Person,
                                keyboardType = KeyboardType.Number
                            )
                        }
                    }

                    // Giờ khởi hành
                    TimePickerField(
                        value = departureTime,
                        onTimeSelected = { departureTime = it },
                        label = "Giờ bay (Tùy chọn)"
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val route = Screen.FlightList.createRoute(origin, destination, departureDate, passengers)
                    navController.navigate(route)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp)), // Đổ bóng cho nút
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB)
                )
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tìm Kiếm Ngay",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Custom Input Field đẹp hơn
@Composable
fun FlightInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.Gray) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF2563EB) // Icon màu xanh chủ đạo
            )
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF2563EB),
            unfocusedBorderColor = Color(0xFFE2E8F0), // Màu viền nhạt khi không focus
            focusedContainerColor = Color(0xFFF8FAFC), // Màu nền nhẹ khi nhập
            unfocusedContainerColor = Color(0xFFF8FAFC)
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}