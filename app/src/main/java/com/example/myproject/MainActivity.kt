package com.example.myproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myproject.presentation.detail.FlightDetailScreen
import com.example.myproject.presentation.home.HomeScreen
import com.example.myproject.presentation.list.FlightListScreen
import com.example.myproject.presentation.login.LoginScreen
import com.example.myproject.presentation.navigation.Screen
import com.example.myproject.presentation.search.SearchFlightScreen
import com.example.myproject.ui.theme.MyProjectTheme
import com.example.myproject.presentation.booking.MyBookingsScreen
import com.example.myproject.presentation.booking.BookingSuccessScreen
import com.example.myproject.presentation.login.RegisterScreen
import dagger.hilt.android.AndroidEntryPoint
import com.example.myproject.presentation.booking.BookingScreen
import com.example.myproject.data.local.DatabaseSeeder // Import Seeder
import javax.inject.Inject // Import Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var databaseSeeder: DatabaseSeeder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 2. SỬA DÒNG NÀY: Gọi từ biến 'databaseSeeder' (chữ thường)
        CoroutineScope(Dispatchers.IO).launch {
            databaseSeeder.seed()
        }

        enableEdgeToEdge()
        setContent {
            MyProjectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        val navController = rememberNavController()

                        NavHost(
                            navController = navController,
                            startDestination = Screen.Login.route
                        ) {
                            // 1. Màn hình Login
                            composable(route = Screen.Login.route) {
                                LoginScreen(navController = navController)
                            }

                            // 2. Màn hình Home
                            composable(route = Screen.Home.route) {
                                HomeScreen(navController = navController)
                            }

                            // 3. Màn hình Search
                            composable(route = Screen.Search.route) {
                                SearchFlightScreen(navController = navController)
                            }

                            // 4. Màn hình Danh sách (Flight List)
                            composable(
                                route = Screen.FlightList.route,
                                arguments = listOf(
                                    navArgument("origin") { type = NavType.StringType },
                                    navArgument("destination") { type = NavType.StringType },
                                    navArgument("date") { type = NavType.StringType },
                                    navArgument("passengers") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val origin = backStackEntry.arguments?.getString("origin") ?: ""
                                val destination = backStackEntry.arguments?.getString("destination") ?: ""
                                val date = backStackEntry.arguments?.getString("date") ?: ""
                                val passengers = backStackEntry.arguments?.getString("passengers") ?: "1"

                                FlightListScreen(
                                    navController = navController,
                                    originArg = if (origin == "all") "" else origin,
                                    destArg = if (destination == "all") "" else destination,
                                    dateArg = if (date == "all") "" else date,
                                    passengersArg = if (passengers == "all") "1" else passengers
                                )
                            }

                            // 5. Màn hình Chi tiết
                            composable(
                                route = Screen.FlightDetail.route,
                                arguments = listOf(navArgument("flightId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val flightId = backStackEntry.arguments?.getString("flightId") ?: ""
                                FlightDetailScreen(navController = navController, flightId = flightId)
                            }

                            // 6. Màn hình Booking
                            composable(
                                route = Screen.Booking.route,
                                arguments = listOf(navArgument("flightId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val flightId = backStackEntry.arguments?.getString("flightId") ?: ""
                                BookingScreen(navController = navController, flightId = flightId)
                            }

                            // 7. Màn hình MyBookings
                            composable(route = Screen.MyBookings.route) {
                                MyBookingsScreen(navController = navController)
                            }

                            // 8. Màn hình Success
                            composable(
                                route = Screen.BookingSuccess.route,
                                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                                BookingSuccessScreen(navController = navController, ticketId = ticketId)
                            }

                            // 9. Màn hình Register
                            composable(route = Screen.Register.route) {
                                RegisterScreen(navController = navController)
                            }
                        }
                    }
                }
            }
        }
    }
}