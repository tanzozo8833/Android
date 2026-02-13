package com.example.myproject.presentation.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // <--- QUAN TRỌNG: Sửa lỗi "Int vs BookedTicket"
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState // <--- QUAN TRỌNG: Sửa lỗi collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myproject.domain.repository.BookedTicket
import com.example.myproject.presentation.list.FlightViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(
    navController: NavController,
    viewModel: FlightViewModel = hiltViewModel()
) {
    // Lấy danh sách vé từ DB (StateFlow)
    val myTickets by viewModel.myBookings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vé của tôi") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F5F5))
        ) {
            if (myTickets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Bạn chưa có vé nào!", color = Color.Gray)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    // Nhờ có import "androidx.foundation.lazy.items"
                    // Hàm items này sẽ hiểu ticket là BookedTicket, không phải là Int
                    items(myTickets) { ticket ->
                        TicketItem(ticket)
                    }
                }
            }
        }
    }
}

// Item hiển thị từng vé
@Composable
fun TicketItem(ticket: BookedTicket) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon vé bên trái
            Icon(
                imageVector = Icons.Default.ConfirmationNumber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))

            // Thông tin vé
            Column {
                Text(
                    text = "${ticket.flight.originCode} ➔ ${ticket.flight.destinationCode}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(text = ticket.flight.airlineName, color = Color.Gray)
                Text(text = "Ngày bay: ${ticket.flight.date}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mã vé: ${ticket.ticketId}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}