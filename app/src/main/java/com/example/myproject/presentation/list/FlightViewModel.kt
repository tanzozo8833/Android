package com.example.myproject.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.local.UserSession
import com.example.myproject.data.local.dao.AppDao
import com.example.myproject.data.local.entities.BookingEntity
import com.example.myproject.domain.model.Flight
import com.example.myproject.domain.model.mockFlights
import com.example.myproject.domain.repository.BookedTicket
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import com.example.myproject.data.local.entities.FlightEntity // Import mới

@HiltViewModel
class FlightViewModel @Inject constructor(
    private val appDao: AppDao,       // <--- Sửa: Dùng AppDao
    private val userSession: UserSession // <--- Thêm: Để biết ai đang đặt vé
) : ViewModel() {

    private val _flights = MutableStateFlow<List<Flight>>(emptyList())
    val flights: StateFlow<List<Flight>> = _flights

    private val _selectedFlight = MutableStateFlow<Flight?>(null)
    val selectedFlight: StateFlow<Flight?> = _selectedFlight

    // --- LOGIC MỚI: Lấy vé từ DB mới và map về model cũ cho UI dùng ---
    val myBookings: StateFlow<List<BookedTicket>> = appDao.getBookingsByUser(userSession.getUserId())
        .map { entities ->
            entities.map { entity ->
                // Mapping tạm thời từ BookingEntity sang BookedTicket (UI Model)
                // Lưu ý: Vì BookingEntity mới không lưu tên hãng bay trực tiếp,
                // ta tạm thời dùng dữ liệu giả hoặc cần query join phức tạp hơn.
                // Để App chạy được, mình sẽ hardcode thông tin flight hiển thị.
                BookedTicket(
                    ticketId = entity.bookingReference,
                    passengerName = "Bạn",
                    flight = Flight( // Tạo flight giả lập từ thông tin booking để hiển thị
                        id = "0",
                        airlineName = "Vietnam Airlines", // Tạm thời
                        date = entity.bookingDate,
                        departureTime = "00:00",
                        arrivalTime = "00:00",
                        originCode = "HAN",
                        destinationCode = "SGN",
                        price = "${entity.totalAmount} đ",
                        duration = "2h"
                    )
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Hàm lưu vé (Đã cập nhật theo cấu trúc mới)
    fun saveBooking(oldTicketModel: BookedTicket) {
        viewModelScope.launch {
            val currentUserId = userSession.getUserId()
            if (currentUserId == -1) return@launch // Chưa đăng nhập thì không lưu

            val newBooking = BookingEntity(
                userId = currentUserId,
                bookingDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                totalAmount = 2500000.0, // Giá tạm tính
                status = "CONFIRMED",
                bookingReference = oldTicketModel.ticketId
            )
            appDao.insertBooking(newBooking)
        }
    }
    fun searchFlights(fromCode: String, toCode: String, date: String, passengers: String) {
        viewModelScope.launch {
            // 1. Tìm ID của sân bay đi và đến
            // Nếu người dùng để trống, ta để ID = 0 (coi như tìm tất cả)
            val originId = if (fromCode.isNotBlank()) appDao.getAirportByCode(fromCode)?.id ?: -1 else 0
            val destId = if (toCode.isNotBlank()) appDao.getAirportByCode(toCode)?.id ?: -1 else 0

            // Nếu nhập mã sân bay sai (không tìm thấy ID), trả về rỗng luôn
            if (originId == -1 || destId == -1) {
                _flights.value = emptyList()
                return@launch
            }

            // 2. Lấy danh sách chuyến bay từ DB (Flow -> List)
            // Lưu ý: searchFlights trong DAO trả về Flow, ta dùng collect để lấy list
            appDao.searchFlights(originId, destId).collect { flightEntities ->

                // 3. Lọc tiếp theo ngày (Filter bằng Kotlin)
                val filteredList = flightEntities.filter { entity ->
                    // Logic check ngày: Entity lưu "14-01-2026 08:00"
                    // User nhập "14-01-2026"
                    // Ta check xem chuỗi trong DB có chứa chuỗi User nhập không
                    val normalizedInputDate = date.replace("/", "-")
                    if (date.isNotBlank()) {
                        entity.departureTime.contains(normalizedInputDate)
                    } else {
                        true
                    }
                }

                // 4. Map từ Entity sang UI Model (Flight)
                val uiFlights = filteredList.map { entity ->
                    // Lấy tên hãng bay (Query thêm hoặc hardcode tạm)
                    // Ở bước Seed, ta quy định: ID 1 = Vietnam Airlines, ID 2 = VietJet
                    val airlineName = when(entity.aircraftId) {
                        1 -> "Vietnam Airlines"
                        2 -> "VietJet Air"
                        else -> "Unknown Airline"
                    }

                    // Tính giá tiền giả định (vì DB chưa có bảng giá chi tiết)
                    val price = if (entity.aircraftId == 1) "2.500.000 đ" else "1.500.000 đ"

                    Flight(
                        id = entity.id.toString(), // Chuyển Int ID sang String
                        airlineName = airlineName,
                        date = entity.departureTime.split(" ")[0], // Lấy phần ngày
                        departureTime = entity.departureTime.split(" ")[1], // Lấy phần giờ
                        arrivalTime = entity.arrivalTime,
                        originCode = fromCode.ifBlank { "ANY" }, // Hiển thị tạm
                        destinationCode = toCode.ifBlank { "ANY" },
                        price = price,
                        duration = "2h 00m"
                    )
                }

                // 5. Cập nhật lên UI
                _flights.value = uiFlights
            }
        }
    }

    fun getFlightById(flightId: String) {
        viewModelScope.launch {
            // 1. Chuyển String ID sang Int (Vì DB dùng Int)
            val id = flightId.toIntOrNull()
            if (id == null) {
                _selectedFlight.value = null
                return@launch
            }

            // 2. Lấy dữ liệu thô từ bảng flights
            val entity = appDao.getFlightById(id)

            if (entity != null) {
                // 3. Lấy thêm thông tin phụ (Sân bay, Máy bay) để hiển thị đẹp
                val originAirport = appDao.getAirportById(entity.originAirportId)
                val destAirport = appDao.getAirportById(entity.destinationAirportId)
                val aircraft = appDao.getAircraftById(entity.aircraftId)

                // 4. Map sang object Flight cho UI
                val flightDetail = Flight(
                    id = entity.id.toString(),
                    // Nếu tìm thấy máy bay thì lấy tên, ko thì lấy mặc định
                    airlineName = aircraft?.model?.split("-")?.firstOrNull()?.trim() ?: "Unknown Airline",
                    date = entity.departureTime.split(" ")[0], // Lấy ngày từ "14-01-2026 08:00"
                    departureTime = entity.departureTime.split(" ")[1],
                    arrivalTime = entity.arrivalTime,
                    // Lấy mã sân bay (HAN, SGN)
                    originCode = originAirport?.code ?: "ORI",
                    destinationCode = destAirport?.code ?: "DES",
                    price = if (entity.aircraftId == 1) "2.500.000 đ" else "1.500.000 đ", // Giá giả định
                    duration = "2h 00m"
                )

                // 5. Cập nhật UI -> Hết Loading
                _selectedFlight.value = flightDetail
            } else {
                _selectedFlight.value = null
            }
        }
    }
}