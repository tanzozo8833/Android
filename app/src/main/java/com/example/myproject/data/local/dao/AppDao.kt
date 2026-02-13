package com.example.myproject.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.myproject.data.local.entities.*
import kotlinx.coroutines.flow.Flow

// Class phụ để chứa dữ liệu JOIN (Dùng cho UI hiển thị vé)
data class BookingWithFlight(
    @Embedded val booking: BookingEntity,
    @Embedded(prefix = "flight_") val flight: FlightEntity
    // Lưu ý: Thực tế cần join nhiều bảng hơn (Ticket -> Seat -> Flight),
    // nhưng ở đây mình join tắt qua ID để App chạy được trước đã.
)

@Dao
interface AppDao {
    // ... (Các hàm cũ insertUser, insertFlight... giữ nguyên) ...

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlight(flight: FlightEntity)

    // Hàm Search giữ nguyên
    @Query("""
        SELECT * FROM flights 
        WHERE (:originId = 0 OR originAirportId = :originId)
        AND (:destId = 0 OR destinationAirportId = :destId)
    """)
    fun searchFlights(originId: Int, destId: Int): Flow<List<FlightEntity>>

    @Query("SELECT * FROM airports")
    fun getAllAirports(): Flow<List<AirportEntity>>

    // --- Booking Operations ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAircraft(aircraft: AircraftEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAirport(airport: AirportEntity)

    // Query lấy vé kèm thông tin chuyến bay (Giả lập logic join để fix lỗi biên dịch)
    // Trong thực tế bạn cần lưu flightId vào booking hoặc join qua bảng Ticket
    // Ở đây mình tạm thời lấy danh sách Booking của User
    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY bookingDate DESC")
    fun getBookingsByUser(userId: Int): Flow<List<BookingEntity>>
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?
    @Query("SELECT COUNT(*) FROM flights")
    suspend fun countFlights(): Int

    // 2. Lấy thông tin sân bay từ mã (VD: nhập "HAN" trả về AirportEntity)
    @Query("SELECT * FROM airports WHERE code = :code LIMIT 1")
    suspend fun getAirportByCode(code: String): AirportEntity?

    // 3. Lấy tên máy bay/hãng bay từ ID (Để hiển thị lên UI)

    @Query("SELECT * FROM flights WHERE id = :id LIMIT 1")
    suspend fun getFlightById(id: Int): FlightEntity?

    // 2. Lấy thông tin sân bay theo ID (để hiển thị HAN, SGN)
    @Query("SELECT * FROM airports WHERE id = :id LIMIT 1")
    suspend fun getAirportById(id: Int): AirportEntity?

    // 3. Lấy thông tin máy bay theo ID (để hiển thị tên Hãng)
    // (Đã có hàm getAircraftById từ bước trước chưa? Nếu chưa thì thêm vào)
    @Query("SELECT * FROM aircrafts WHERE id = :id LIMIT 1")
    suspend fun getAircraftById(id: Int): AircraftEntity?
}