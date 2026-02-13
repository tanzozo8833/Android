package com.example.myproject.domain.model

data class Flight(
    val id: String,
    val airlineName: String,
    val date: String,            // Quan trọng: Phải có trường date
    val departureTime: String,
    val arrivalTime: String,
    val originCode: String,
    val destinationCode: String,
    val price: String,
    val duration: String
)

// Dữ liệu giả
val mockFlights = listOf(
    Flight("1", "Vietnam Airlines", "14-01-2026", "08:00", "10:00", "HAN", "SGN", "2.500.000 đ", "2h 00m"),
    Flight("2", "VietJet Air", "14-01-2026", "09:30", "11:30", "HAN", "SGN", "1.800.000 đ", "2h 00m"),
    Flight("3", "Bamboo Airways", "15-01-2026", "14:00", "16:00", "HAN", "DN", "2.200.000 đ", "2h 00m"),
    Flight("4", "Vietnam Airlines", "14-01-2026", "18:00", "20:00", "HAN", "DN", "2.800.000 đ", "2h 00m"),
    Flight("5", "VietJet Air", "14-01-2026", "21:00", "23:00", "HAN", "SGN", "1.500.000 đ", "2h 00m"),
)