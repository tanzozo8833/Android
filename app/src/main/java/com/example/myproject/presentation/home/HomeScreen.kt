package com.example.myproject.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myproject.presentation.navigation.Screen
import com.example.myproject.presentation.login.AuthViewModel
import androidx.hilt.navigation.compose.hiltViewModel
@Composable
fun HomeScreen(navController: NavController,
               authViewModel: AuthViewModel = hiltViewModel()) { // Thêm tham số navController
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Chào mừng đến với Flight App!")

        Spacer(modifier = Modifier.height(16.dp))

// Nút cũ
        Button(onClick = { navController.navigate(Screen.Search.route) }) {
            Text(text = "Đặt vé ngay")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(onClick = {
            navController.navigate(Screen.MyBookings.route)
        }) {
            Text(text = "Xem vé đã đặt")
        }
        Spacer(modifier = Modifier.height(32.dp))

        // Nút Đăng Xuất
        TextButton(onClick = {
            authViewModel.logout()
            // Quay về màn hình Login và xóa hết lịch sử back
            navController.navigate(Screen.Login.route) {
                popUpTo(0) // Xóa sạch Backstack
            }
        }) {
            Text("Đăng xuất", color = Color.Red)
        }
    }
}