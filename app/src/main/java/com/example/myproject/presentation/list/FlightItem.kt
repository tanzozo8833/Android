package com.example.myproject.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api // Import dòng này
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myproject.domain.model.Flight

// Thêm dòng OptIn này để sửa lỗi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightItem(
    flight: Flight,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Hàng 1: Tên hãng và Giá tiền
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = flight.airlineName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Text(
                    text = flight.price,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hàng 2: Giờ đi -> Giờ đến
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Bên trái: Giờ đi
                Column {
                    Text(text = flight.departureTime, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = flight.originCode, color = Color.Gray)
                }

                // Ở giữa: Thời gian bay
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "--- ${flight.duration} ---", color = Color.LightGray)
                }

                // Bên phải: Giờ đến
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = flight.arrivalTime, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = flight.destinationCode, color = Color.Gray)
                }
            }
        }
    }
}