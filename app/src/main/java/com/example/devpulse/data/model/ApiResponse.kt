package com.example.devpulse.data.model

data class ApiResponse<T>(
    val data: T? = null,
    val errorCode: Int = -1,
    val errorMsg: String = ""

){
    val isSuccess: Boolean
        get() = errorCode == 0
}
