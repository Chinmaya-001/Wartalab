package com.mobidev.wartalab.data.repository

import com.mobidev.wartalab.Networking.AuthApi
import com.mobidev.wartalab.data.remote.LoginRequest
import com.mobidev.wartalab.data.remote.User


class AuthRepository {

    private val api = AuthApi()



    suspend fun register(name: String, email: String, password: String, fcmToken: String) =
        api.register(LoginRequest(name, email, password,fcmToken))

    suspend fun login(name: String, email: String, password: String, fcmToken: String) =
        api.login(LoginRequest(name = name, email = email, password = password, fcmToken))

    suspend fun getUserByEmail(email: String) =
        api.getUserByEmail(email)

    suspend fun getUsersByEmail(email: String) = api.getUsersByEmail(email)

    suspend fun getUserById(id: Long) = api.getUserById(id)

    suspend fun updateUser(id: Long, name: String, password: String) = api.updateUser(id, name, password)
}