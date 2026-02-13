package com.example.myproject.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.local.UserSession
import com.example.myproject.data.local.dao.AppDao
import com.example.myproject.data.local.entities.UserEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val appDao: AppDao,
    private val userSession: UserSession
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    fun checkLoginStatus(): Boolean = userSession.isLoggedIn()

    // 1. Đăng nhập bằng Email
    fun login(email: String, passwordHash: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            // Tìm user theo Email thay vì Username
            val user = appDao.getUserByEmail(email)

            if (user != null && user.passwordHash == passwordHash) {
                userSession.saveUserSession(user.id, user.username)
                _loginState.value = LoginState.Success
            } else {
                _loginState.value = LoginState.Error("Sai Email hoặc Mật khẩu!")
            }
        }
    }

    // 2. Đăng ký (Có check nhập lại mật khẩu)
    fun register(email: String, password: String, confirmPass: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            // Check logic cơ bản
            if (password != confirmPass) {
                _loginState.value = LoginState.Error("Mật khẩu nhập lại không khớp!")
                return@launch
            }
            if (password.length < 6) {
                _loginState.value = LoginState.Error("Mật khẩu phải từ 6 ký tự trở lên!")
                return@launch
            }

            // Check email đã tồn tại chưa
            val existingUser = appDao.getUserByEmail(email)
            if (existingUser != null) {
                _loginState.value = LoginState.Error("Email này đã được sử dụng!")
                return@launch
            }

            // Tạo user mới
            // Vì form đăng ký chỉ có Email/Pass, ta tự sinh các trường còn thiếu
            val newUser = UserEntity(
                username = email.substringBefore("@"), // Lấy phần trước @ làm username
                passwordHash = password,
                fullName = "New User", // Mặc định
                email = email,
                phone = "",
                role = "USER",
                createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            )

            appDao.insertUser(newUser)
            _loginState.value = LoginState.RegisterSuccess
        }
    }

    fun logout() {
        userSession.logout()
        _loginState.value = LoginState.Idle
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    object RegisterSuccess : LoginState()
    data class Error(val message: String) : LoginState()
}