package com.example.myproject.data.local

import android.content.Context
import android.content.SharedPreferences

class UserSession(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
    }

    // Lưu thông tin khi đăng nhập thành công
    fun saveUserSession(userId: Int, username: String) {
        prefs.edit()
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .apply()
    }

    // Lấy ID người dùng hiện tại (Trả về -1 nếu chưa đăng nhập)
    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    // Kiểm tra đã đăng nhập chưa
    fun isLoggedIn(): Boolean {
        return getUserId() != -1
    }

    // Đăng xuất (Xóa dữ liệu)
    fun logout() {
        prefs.edit().clear().apply()
    }
}