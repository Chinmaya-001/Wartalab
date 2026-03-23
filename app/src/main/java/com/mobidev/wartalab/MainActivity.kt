package com.mobidev.wartalab

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.activity.viewModels
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.firebase.messaging.FirebaseMessaging
import com.mobidev.wartalab.data.viewModel.AuthViewModel
import com.mobidev.wartalab.data.viewModel.ChatViewModel
import com.mobidev.wartalab.manager.TokenManager
import com.mobidev.wartalab.ui.navigation.AppNavigation
import com.mobidev.wartalab.ui.theme.WartalabTheme

class MainActivity : ComponentActivity() {

    
    private val AuthViewModel: AuthViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {

        //Request to give notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }

        // Get Firebase token
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    Log.d("FCM", "Token: $token")
                    // Send this token to your backend
                    saveFcmToken(token)
                }
            }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WartalabTheme {
                val isLoggedIn by AuthViewModel.isLoggedIn.collectAsState()

                if (isLoggedIn == null) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    val navController = rememberNavController()
                    val currentRoute =
                        navController.currentBackStackEntryAsState().value
                            ?.destination
                            ?.route
                            
                    val startDestination = if (isLoggedIn == true) {
                        com.mobidev.wartalab.ui.navigation.Routes.homescreen
                    } else {
                        com.mobidev.wartalab.ui.navigation.Routes.login
                    }

                    // Handle notification click — navigate to chat screen
                    LaunchedEffect(Unit) {
                        val navigateTo = intent?.getStringExtra("navigateTo")
                        if (navigateTo == "chat") {
                            val userId = intent?.getStringExtra("userId")
                            val userEmail = intent?.getStringExtra("userEmail") ?: "User"
                            if (userId != null) {
                                navController.navigate("chat/$userId/$userEmail")
                            }
                        }
                    }
                            
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        AppNavigation(
                            innerPadding, 
                            navController, 
                            AuthViewModel, 
                            chatViewModel,
                            startDestination = startDestination
                        )
                    }
                }
            }
        }
    }

    private fun saveFcmToken(token: String) {
        val tokenManager = TokenManager(this)
        lifecycleScope.launch {
            tokenManager.saveFcmToken(token)
        }
    }
}



