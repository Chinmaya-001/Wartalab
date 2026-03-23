package com.mobidev.wartalab.data.viewModel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mobidev.wartalab.data.remote.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.mobidev.wartalab.data.repository.AuthRepository
import com.mobidev.wartalab.manager.SessionManager
import com.mobidev.wartalab.manager.TokenManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlin.let

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()

    private val tokenManager = TokenManager(application)

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            val token = tokenManager.getToken()
            val userId = tokenManager.getUserId()
            
            if (token != null && userId != null) {
                SessionManager.token = token
                SessionManager.userId = userId
                _isLoggedIn.value = true
            } else {
                _isLoggedIn.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearAuthData()
            SessionManager.token = null
            SessionManager.userId = null
            _isLoggedIn.value = false
        }
    }


    fun login(name: String, email: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val fcmToken = tokenManager.getFcmToken() ?: ""
                val response = repository.login(name, email, password,fcmToken)

                if (response.success) {
                    val token = response.data?.token
                    Log.d("AUTH_VIEW_MODEL", "Login Success! Token: ${if (token != null) "RECEIVED" else "MISSING"}")
                    val userId = response.data?.user?.id
                    
                    if (token != null && userId != null) {
                        SessionManager.token = token
                        SessionManager.userId = userId
                        tokenManager.saveAuthData(token, userId)
                        _isLoggedIn.value = true
                    }
                    
                    onResult(true)
                } else {
                    Log.e("AUTH_LOGIN", "Login failed — success=false, message: ${response.message}")
                    onResult(false)
                }

            } catch (e: Exception) {
                Log.e("AUTH_LOGIN", "Login exception: ${e.message}", e)
                onResult(false)
            }
        }
    }

    fun register(name: String, email: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val fcmToken = tokenManager.getFcmToken() ?: ""
                val response = repository.register(name, email, password, fcmToken)

                if (response.success) {
                    val token = response.data?.token
                    val userId = response.data?.user?.id

                    if (token != null && userId != null) {
                        SessionManager.token = token
                        SessionManager.userId = userId
                        tokenManager.saveAuthData(token, userId)
                        _isLoggedIn.value = true
                    }
                    
                    onResult(true)
                } else {
                    onResult(false)
                }

            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users = _users.asStateFlow()
    fun getUsersByEmail(email: String) {
        viewModelScope.launch {
            try {
                if (SessionManager.token == null) {
                    tokenManager.getToken()?.let {
                        SessionManager.token = it
                    }
                }
                val response = repository.getUsersByEmail(email)

                if (response.success && response.data != null) {
                    val currentUserId = SessionManager.userId
                    _users.value = response.data.filter { it.id != currentUserId }
                } else {
                    _users.value = emptyList()
                }
            } catch (e: Exception) {
                android.util.Log.e("AUTH_VIEW_MODEL", "Search Error: ${e.message}", e)
                _users.value = emptyList()
            }
        }
    }


    private val _searchedUsersById = MutableStateFlow<User?>(null)
    val searchedUsers = _searchedUsersById.asStateFlow()

    fun getUserById(id: Long) {
        viewModelScope.launch {
            try {
                if (SessionManager.token == null) {
                    tokenManager.getToken()?.let {
                        SessionManager.token = it
                    }
                }

                val response = repository.getUserById(id)

                if (response.success && response.data != null) {
                   Log.d("AUTH_VIEW_MODEL", "Search Success: Found User ${response.data}")
                    _searchedUsersById.value = response.data
                } else {
                    Log.w("AUTH_VIEW_MODEL", "Search Result: No user found or success is false")
                    _searchedUsersById.value = null
                }
            }
            catch (e : Exception){
                android.util.Log.e("AUTH_VIEW_MODEL", "Search Error: ${e.message}", e)
                _searchedUsersById.value = null
            }
        }
    }

    private var _updatedUser = MutableStateFlow<User?>(null)
    val updatedUser = _updatedUser.asStateFlow()

    fun updateUser(
        id: Long,
        name: String,
        password: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                if (SessionManager.token == null) {
                    tokenManager.getToken()?.let {
                        SessionManager.token = it
                    }
                }

                val response = repository.updateUser(id,name,password)

                if (!response.success && response.data == null){
                    _updatedUser.value = null
                    onResult(false)
                    Log.d("AUTH_VIEW_MODEL", "Update Error: ${response.message}")
                }else{
                    _updatedUser.value = response.data
                    onResult(true)
                }
            } catch (
                e: Exception
            ) {
               Log.e(
                    "AUTH_VIEW_MODEL",
                    "Update Error: ${e.message}",
                    e
                )
                _updatedUser.value = null
            }
        }
    }
}
