package com.mobidev.wartalab.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mobidev.wartalab.data.viewModel.AuthViewModel
import com.mobidev.wartalab.ui.auth.LoginScreen
import com.mobidev.wartalab.ui.Home.HomeScreen
import com.mobidev.wartalab.ui.chat.NewChatScreen
import com.mobidev.wartalab.ui.chat.ChatScreen
import com.mobidev.wartalab.data.viewModel.ChatViewModel
import com.mobidev.wartalab.ui.Profile.ProfileScreen
import com.mobidev.wartalab.ui.Profile.UpdateDetailsScreen

@Composable
fun AppNavigation(
    innerPadding: PaddingValues,
    navController: NavHostController,
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel,
    startDestination: String = Routes.login
) {

    // Shared OrderViewModel so Dashboard and OrderScreen stay in sync

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.login) {
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.homescreen)
                }
            )
        }
        composable(Routes.homescreen) {
            HomeScreen(
                navController = navController,
                innerPadding = innerPadding,
                authViewModel = authViewModel,
                chatViewModel = chatViewModel
            )
        }
        composable(Routes.newChatScreen){
            NewChatScreen(
                navController = navController,
                authViewModel = authViewModel,
                chatViewModel = chatViewModel
            )

        }
        composable(Routes.chatScreen) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")?.toLongOrNull() ?: 0L
            val userEmail = backStackEntry.arguments?.getString("userEmail") ?: "User"
            ChatScreen(
                innerPadding = innerPadding,
                navController = navController,
                chatViewModel = chatViewModel,
                authViewModel = authViewModel,
                personId = userId,
                targetUser = userEmail
            )
        }
        composable(Routes.profile){
            ProfileScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }
        composable(Routes.editDetails){
            UpdateDetailsScreen(
                navController,
                authViewModel
            )
        }
    }
}