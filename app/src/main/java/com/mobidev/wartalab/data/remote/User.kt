package com.mobidev.wartalab.data.remote

import com.google.gson.annotations.SerializedName

data class User (
    val id: Long,
    val name: String,
    val email: String,
    val password: String,
    val fcmToken: String
)

data class LoginRequest(
    val name: String,
    val email: String,
    val password: String,
    val fcmToken: String
)

data class LoginResponse(
    @SerializedName("jwt")
    val token: String,
    val user: User
)