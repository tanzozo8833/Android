package com.example.myproject.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myproject.domain.repository.BookedTicket
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    // Hàm thêm vé (suspend để chạy background)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(ticket: BookedTicket)

    // Hàm lấy tất cả vé, trả về Flow (tự động cập nhật UI khi dữ liệu thay đổi)
    @Query("SELECT * FROM bookings ORDER BY bookingDate DESC")
    fun getAllBookings(): Flow<List<BookedTicket>>
}