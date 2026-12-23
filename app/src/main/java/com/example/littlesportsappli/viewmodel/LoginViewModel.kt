package com.example.littlesportsappli.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.littlesportsappli.UserInfo

class LoginViewModel: ViewModel() {
    // ユーザー情報
    var currentUser by mutableStateOf<UserInfo?>(null)
        private set

    // チェック中フラグ
    var isChecking by mutableStateOf(true)
        private set

    fun updateUserInfo(user: UserInfo?) {
        currentUser = user
        isChecking = false
    }

    fun setLoading(loading: Boolean) {
        isChecking = loading
    }
}