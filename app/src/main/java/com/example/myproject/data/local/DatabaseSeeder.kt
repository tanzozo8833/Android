package com.example.myproject.data.local

import com.example.myproject.data.local.dao.AppDao
import com.example.myproject.data.local.entities.AircraftEntity
import com.example.myproject.data.local.entities.AirportEntity
import com.example.myproject.data.local.entities.FlightEntity
import javax.inject.Inject

class DatabaseSeeder @Inject constructor(
    private val appDao: AppDao
) {
    suspend fun seed() {
        // Chỉ nạp nếu DB chưa có chuyến bay nào
        if (appDao.countFlights() > 0) return

        // 1. Tạo Máy bay
        appDao.insertAircraft(AircraftEntity(id = 1, model = "Boeing 787", totalCapacity = 300))
        appDao.insertAircraft(AircraftEntity(id = 2, model = "Airbus A321", totalCapacity = 200))

        // 2. Tạo Sân bay (QUAN TRỌNG: ID phải khớp)
        appDao.insertAirport(AirportEntity(id = 1, code = "HAN", name = "Noi Bai", city = "Hanoi"))
        appDao.insertAirport(AirportEntity(id = 2, code = "SGN", name = "Tan Son Nhat", city = "HCM"))
        appDao.insertAirport(AirportEntity(id = 3, code = "DAD", name = "Da Nang", city = "Da Nang"))

        // 3. Tạo Chuyến bay (Ngày đi phải khớp format "dd/MM/yyyy")
        // Lưu ý: FlightViewModel đang lọc chuỗi ngày dạng "14-01-2026"
        val date1 = "14-01-2026"
        val date2 = "15-01-2026"

        val flights = listOf(
            // HAN -> SGN (Ngày 14/01)
            FlightEntity(flightCode = "VN01", aircraftId = 1, originAirportId = 1, destinationAirportId = 2, departureTime = "$date1 08:00", arrivalTime = "10:00", status = "Active"),
            FlightEntity(flightCode = "VJ02", aircraftId = 2, originAirportId = 1, destinationAirportId = 2, departureTime = "$date1 09:30", arrivalTime = "11:30", status = "Active"),
            FlightEntity(flightCode = "VN03", aircraftId = 1, originAirportId = 1, destinationAirportId = 2, departureTime = "$date1 14:00", arrivalTime = "16:00", status = "Active"),

            // SGN -> HAN (Ngày 14/01)
            FlightEntity(flightCode = "VN04", aircraftId = 1, originAirportId = 2, destinationAirportId = 1, departureTime = "$date1 10:00", arrivalTime = "12:00", status = "Active"),

            // HAN -> DAD (Ngày 15/01)
            FlightEntity(flightCode = "VN05", aircraftId = 1, originAirportId = 1, destinationAirportId = 3, departureTime = "$date2 07:00", arrivalTime = "08:15", status = "Active")
        )

        flights.forEach { appDao.insertFlight(it) }
    }
}