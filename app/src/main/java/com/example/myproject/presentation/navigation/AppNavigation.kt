package com.example.myproject.presentation.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login_screen")
    data object Home : Screen("home_screen")
    data object Search : Screen("search_screen")
    data object FlightList : Screen("flight_list_screen/{origin}/{destination}/{date}/{passengers}") {

        fun createRoute(origin: String, destination: String, date: String, passengers: String): String {
            val safeOrigin = if (origin.isBlank()) "all" else origin
            val safeDest = if (destination.isBlank()) "all" else destination

            // Xử lý ngày: Nếu rỗng thì là "all", nếu có "/" thì đổi thành "-" để không lỗi URL
            val safeDate = if (date.isBlank()) "all" else date.replace("/", "-")
            val safePassengers = if (passengers.isBlank()) "1" else passengers

            return "flight_list_screen/$safeOrigin/$safeDest/$safeDate/$safePassengers"
        }
    }
    data object FlightDetail : Screen("flight_detail_screen/{flightId}") {
        fun createRoute(flightId: String) = "flight_detail_screen/$flightId"
    }
    data object Booking : Screen("booking_screen/{flightId}") {
        fun createRoute(flightId: String) = "booking_screen/$flightId"
    }
    data object MyBookings : Screen("my_bookings_screen")
    data object BookingSuccess : Screen("booking_success_screen/{ticketId}") {
        fun createRoute(ticketId: String) = "booking_success_screen/$ticketId"
    }
    data object Register : Screen("register_screen")
}