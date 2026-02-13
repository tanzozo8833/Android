package com.example.myproject.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// 9. Bảng Bookings (bookingsDTO) - Đơn hàng tổng
@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val bookingDate: String,
    val totalAmount: Double,
    val status: String,          // Confirmed, Cancelled
    val bookingReference: String // Mã đặt chỗ (PNR)
)

// 10. Bảng Tickets (ticketsDTO) - Vé cho từng hành khách
@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingId: Int,
    val flightSeatId: Int,
    val passengerName: String,
    val passengerIcNumber: String, // Số CMND/Hộ chiếu
    val ticketNumber: String,
    val status: String
)

// 11. Bảng Payments (paymentsDTO)
@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingId: Int,
    val transactionDate: String,
    val transactionId: String,
    val amount: Double,
    val status: String
)