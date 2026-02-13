package com.example.myproject.domain.repository

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myproject.domain.model.Flight
import java.util.UUID

// @Entity: Khai báo đây là một bảng tên là "bookings"
@Entity(tableName = "bookings")
data class BookedTicket(
    @PrimaryKey val ticketId: String = UUID.randomUUID().toString().substring(0, 8).uppercase(),
    val passengerName: String,
    val bookingDate: Long = System.currentTimeMillis(),

    // @Embedded: Nhúng các trường của Flight (id, airlineName...) thẳng vào bảng bookings
    // Room sẽ tự động trải phẳng (flatten) object Flight ra thành các cột
    @Embedded(prefix = "flight_")
    val flight: Flight
)