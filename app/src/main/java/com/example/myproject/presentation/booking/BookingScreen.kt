package com.example.myproject.presentation.booking

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myproject.presentation.navigation.Screen
import com.example.myproject.domain.repository.BookedTicket // Import mới
import androidx.hilt.navigation.compose.hiltViewModel // Import mới
import com.example.myproject.presentation.list.FlightViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavController,
    flightId: String,
    // Inject ViewModel để lấy thông tin chuyến bay từ ID
    viewModel: FlightViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(flightId) {
        viewModel.getFlightById(flightId)
    }
    val flight by viewModel.selectedFlight.collectAsState()
    // Biến lưu thông tin khách hàng
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thông tin hành khách") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    if (fullName.isBlank() || email.isBlank() || phoneNumber.isBlank()) {
                        Toast.makeText(context, "Vui lòng điền đủ thông tin!", Toast.LENGTH_SHORT).show()
                    } else {
                        // --- LOGIC LƯU VÉ MỚI ---
                        flight?.let { flightData ->
                            val newTicket = BookedTicket(
                                flight = flightData,
                                passengerName = fullName
                            )

                            // GỌI DB THAY VÌ OBJECT CŨ
                            viewModel.saveBooking(newTicket)
                            navController.navigate(Screen.BookingSuccess.createRoute(newTicket.ticketId)) {
                                // Xóa màn hình Booking khỏi lịch sử lùi (Back Stack) để user không back lại form nhập được
                                popUpTo(Screen.Booking.route) { inclusive = true }
                            }
                        }
                        // ------------------------
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Xác nhận & Thanh toán", fontSize = 18.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()) // Cho phép cuộn nếu màn hình nhỏ
        ) {
            Text(
                text = "Thông tin liên hệ",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Vé điện tử sẽ được gửi tới địa chỉ này",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Input: Họ tên
            BookingInput(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Họ và tên",
                icon = Icons.Default.Person
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Input: Email
            BookingInput(
                value = email,
                onValueChange = { email = it },
                label = "Địa chỉ Email",
                icon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Input: Số điện thoại
            BookingInput(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = "Số điện thoại",
                icon = Icons.Default.Phone,
                keyboardType = KeyboardType.Phone
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Card tóm tắt (Optional)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)), // Màu cam nhạt
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Lưu ý quan trọng:", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Vui lòng kiểm tra kỹ email để nhận vé.")
                    Text("• Mang theo giấy tờ tùy thân khi ra sân bay.")
                }
            }
        }
    }
}

// Component nhập liệu tái sử dụng
@Composable
fun BookingInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}