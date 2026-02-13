package com.example.myproject.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myproject.data.local.dao.AppDao
import com.example.myproject.data.local.entities.*

@Database(
    entities = [
        UserEntity::class,
        NotificationEntity::class,
        SystemLogEntity::class,
        AircraftEntity::class,
        AirportEntity::class,
        FlightEntity::class,
        FlightClassEntity::class,
        FlightSeatEntity::class,
        BookingEntity::class,
        TicketEntity::class,
        PaymentEntity::class
    ],
    version = 2, // Tăng version lên vì schema thay đổi cực lớn
    exportSchema = false
)
abstract class FlightDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}