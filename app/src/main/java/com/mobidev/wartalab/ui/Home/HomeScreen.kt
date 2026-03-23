package com.mobidev.wartalab.ui.Home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mobidev.wartalab.data.viewModel.AuthViewModel
import com.mobidev.wartalab.data.viewModel.ChatViewModel
import com.mobidev.wartalab.manager.SessionManager
import com.mobidev.wartalab.ui.navigation.Routes
import com.mobidev.wartalab.ui.theme.urbanist


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    innerPadding: PaddingValues,
    authViewModel: AuthViewModel,
    chatViewModel: ChatViewModel
) {

    var query by remember { mutableStateOf("") }
    val recentChats by chatViewModel.recentChats.collectAsState()
    val currentUserId = SessionManager.userId ?: 0L

    // Fetch recent chats when screen opens
    LaunchedEffect(Unit) {
        chatViewModel.fetchRecentChats()
    }

    Scaffold(
        topBar = {
            TopAppBars(
                innerPadding = innerPadding,
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Routes.login) {
                        popUpTo(0) // clear the entire navigation backstack
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Routes.newChatScreen)
                },
                containerColor = Color(0xFF315929),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(8.dp)
                    .size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Icon",
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    ) { scaffoldPadding ->

        LazyColumn(
            modifier = Modifier
                .background(
                    color = Color(0xFFFAF8FF)
                )
                .fillMaxSize()
                .padding(scaffoldPadding)

        ) {
            item {
                Text(
                    text = "RECENT",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = Color(0xFF7A798C),
                    fontFamily = urbanist,
                    modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp)
                )
            }
            if (recentChats.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Outlined.Person,
                            contentDescription = "No Chats",
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No conversations yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray,
                            fontFamily = urbanist
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap + to start a new chat",
                            fontSize = 14.sp,
                            color = Color.Gray.copy(alpha = 0.7f),
                            fontFamily = urbanist
                        )
                    }
                }
            } else {
                items(recentChats) { message ->
                    // Figure out the partner's ID and name
                    val partnerId = if (message.senderId == currentUserId) {
                        message.receiverId
                    } else {
                        message.senderId
                    }
                    val partnerName = if (message.senderId == currentUserId) {
                        message.receiverName ?: "User $partnerId"
                    } else {
                        message.senderName ?: "User $partnerId"
                    }

                    ChatBar(
                        personName = partnerName,
                        message = message.content,
                        timestamp = message.timestamp,
                        unreadCount = message.unreadCount,
                        onClickListener = {
                            navController.navigate("chat/$partnerId/$partnerName")
                        }
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBars(
    innerPadding: PaddingValues,
    onLogoutClick: () -> Unit
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White)
            .statusBarsPadding()
            .padding(top = 16.dp, bottom = 12.dp)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar Placeholder mapping to mockup
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFFA7E5A5)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Person,
                contentDescription = "Profile",
                tint = Color(0xFF333333)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = "Wartalab",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF315929),
            fontFamily = urbanist,
            modifier = Modifier.weight(1f)
        )
        
        IconButton(onClick = onLogoutClick) {
            Icon(
                Icons.Filled.ExitToApp,
                contentDescription = "Settings / Logout",
                modifier = Modifier.size(28.dp),
                tint = Color(0xFF6B6A78)
            )
        }
    }
}

@Composable
fun ChatBar(
    personName: String,
    message: String,
    timestamp: String = "",
    unreadCount: Int = 0,
    onClickListener: () -> Unit
) {
    // Generate a beautiful color based on name for avatar background
    val avatarColor = remember(personName) {
        val colors = listOf(Color(0xFF7A66FF), Color(0xFF42CBA5), Color(0xFF38B6FF), Color(0xFFFF9E7E))
        colors[Math.abs(personName.hashCode()) % colors.size]
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable { onClickListener() },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(32.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 12.dp, horizontal = 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Structure with optional online dot
            Box(
                modifier = Modifier.size(56.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(shape = CircleShape)
                        .background(color = avatarColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = personName.firstOrNull()?.uppercase() ?: "",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = urbanist
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = personName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = urbanist,
                        color = Color(0xFF14132A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (timestamp.isNotEmpty()) {
                        val displayTime = try {
                            val parts = timestamp.split("T")
                            if (parts.size > 1) parts[1].substring(0, 5) else timestamp
                        } catch (_: Exception) { timestamp }

                        Text(
                            text = displayTime,
                            fontSize = 12.sp,
                            color = Color(0xFF868595),
                            fontWeight = FontWeight.Medium,
                            fontFamily = urbanist,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF868595),
                        fontFamily = urbanist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF5A3BFF))
                        )
                    }
                }
            }
        }
    }
}