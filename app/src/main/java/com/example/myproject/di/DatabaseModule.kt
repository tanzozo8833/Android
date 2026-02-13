package com.example.myproject.di

import android.content.Context
import androidx.room.Room
import com.example.myproject.data.local.BookingDao
import com.example.myproject.data.local.FlightDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.example.myproject.data.local.dao.AppDao // Import mới
import com.example.myproject.data.local.UserSession
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideFlightDatabase(@ApplicationContext context: Context): FlightDatabase {
        return Room.databaseBuilder(
            context,
            FlightDatabase::class.java,
            "flight_app_db"
        )
            .fallbackToDestructiveMigration() // QUAN TRỌNG: Xóa dữ liệu cũ nếu schema thay đổi
            .build()
    }

    // Đổi tên hàm này
    @Provides
    fun provideAppDao(database: FlightDatabase): AppDao {
        return database.appDao()
    }
    @Provides
    @Singleton
    fun provideUserSession(@ApplicationContext context: Context): UserSession {
        return UserSession(context)
    }
}