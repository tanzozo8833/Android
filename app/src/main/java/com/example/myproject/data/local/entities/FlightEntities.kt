package com.example.myproject.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// 4. Bảng Aircrafts (aircraftsDTO)
@Entity(tableName = "aircrafts")
data class AircraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val model: String,
    val totalCapacity: Int
)

// 5. Bảng Airports (airportsDTO)
@Entity(tableName = "airports")
data class AirportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,  // Ví dụ: HAN, SGN
    val name: String,
    val city: String
)

// 6. Bảng Flights (flightsDTO)
@Entity(tableName = "flights")
data class FlightEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val flightCode: String,
    val aircraftId: Int,
    val originAirportId: Int,
    val destinationAirportId: Int,
    val departureTime: String, // ISO8601
    val arrivalTime: String,   // ISO8601
    val status: String         // Scheduled, Delayed...
)

// 7. Bảng FlightClasses (flightclassesDTO) - Hạng vé (Thương gia/Phổ thông)
@Entity(tableName = "flight_classes")
data class FlightClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val flightId: Int,
    val classType: String, // Economy, Business
    val price: Double,
    val totalSeats: Int,
    val bookedSeats: Int,
    val info: String
)

// 8. Bảng FlightSeats (flightseatsDTO) - Ghế ngồi cụ thể
@Entity(tableName = "flight_seats")
data class FlightSeatEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val seatNumber: String, // 12A, 12B...
    val classTypeId: Int,
    val status: String,     // Available, Booked
    val info: String
)