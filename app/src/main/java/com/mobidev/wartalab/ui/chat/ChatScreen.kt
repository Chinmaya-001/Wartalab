package com.mobidev.wartalab.ui.chat

import android.R.attr.contentDescription
import android.R.attr.tint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mobidev.wartalab.data.remote.Message
import com.mobidev.wartalab.data.viewModel.AuthViewModel
import com.mobidev.wartalab.data.viewModel.ChatViewModel
import com.mobidev.wartalab.ui.theme.urbanist


@Composable
fun ChatScreen(
    innerPadding : PaddingValues,
    navController: NavController,
    chatViewModel: ChatViewModel,
    authViewModel: AuthViewModel,
    personId: Long,
    targetUser: String
){
    var messageText by remember { mutableStateOf("") }
    val messages by chatViewModel.messages.collectAsState()
    val currentUserId = com.mobidev.wartalab.manager.SessionManager.userId ?: 0L
    val context = LocalContext.current
    var previousSize by remember { mutableIntStateOf(0) }

    // Handle chat history fetching (Instant + Periodic polling fallback)
    LaunchedEffect(personId) {
        while (true) {
            chatViewModel.fetchChatHistory(personId)
            kotlinx.coroutines.delay(2000) // Poll every 2 seconds
        }
    }

    // Still fetch history on every keystroke if requested aggressively
    LaunchedEffect(messageText) {
        if (messageText.isNotEmpty()) {
            chatViewModel.fetchChatHistory(personId)
        }
    }

    val listState = rememberLazyListState()

    // Auto-scroll to the bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            val lastMessage = messages.last()

            // Play sound if this is a newly added message (not initial load) and received from someone else
            if (previousSize > 0 && messages.size > previousSize && lastMessage.senderId != currentUserId) {
                try {
                    val uri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
                    val ringtone = android.media.RingtoneManager.getRingtone(context, uri)
                    ringtone?.play()
                } catch (e: Exception) {
                    android.util.Log.e("CHAT", "Failed to play notification sound", e)
                }
            }
            previousSize = messages.size

            // Give layout a tiny moment to add the new Bubble before scrolling
            kotlinx.coroutines.delay(100)
            listState.animateScrollToItem(messages.size - 1)
        }
    }
    Scaffold(
        topBar ={
            TopApp(
                innerPadding = innerPadding,
                navController = navController,
                targetUser = targetUser
            )
        },
        bottomBar = {
            MessageInputBar(
                message = messageText,
                onMessageChange = { messageText = it },
                onSendClick = {
                    if (messageText.isNotBlank()) {
                        chatViewModel.sendMessage(messageText, personId)
                        messageText = "" // clear input
                    }
                }
            )
        }
    ) {innerPadding ->

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)

        ) {items(messages){
            msg ->
            MessageBar(message = msg, position = msg.senderId == currentUserId)
        }

        }
    }
}

@Composable
fun TopApp(
    innerPadding: PaddingValues,
    navController: NavController,
    targetUser: String
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    navController.popBackStack()
                },

                ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = targetUser,
                fontSize = 18.sp,
                fontFamily = urbanist
            )
        }
            Spacer(modifier = Modifier.height(2.dp))
            HorizontalDivider(
                color = Color.LightGray,
                thickness = 1.dp
            )
    }
}

@Composable
fun MessageBar(
    message: Message,
    position: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = if (position) Arrangement.End else Arrangement.Start
    ) {

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (position) Color(0xFFDCF8C6) else Color(0xFFE8E8E8)
                )
                .widthIn(max = 260.dp)
                .padding(10.dp)
        ) {

            Text(
                text = message.content,
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier.padding(end = 20.dp)
            )

            if (position) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(vertical = 10.dp)
                        .offset(y=14.dp, x = if(!message.isRead) 4.dp else (12).dp)

                ) {
                    if (message.isRead) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "Read",
                            modifier = Modifier.size(14.dp),
                            tint = Color.Black
                        )
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "Read",
                            modifier = Modifier
                                .size(14.dp)
                                .offset(x = (-8).dp),
                            tint = Color.Black
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "Unread",
                            modifier = Modifier.size(14.dp),
                            tint = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageInputBar(
    message: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .imePadding()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // ✍️ Outlined TextField
        OutlinedTextField(
            value = message,
            onValueChange = onMessageChange,
            modifier = Modifier
                .weight(1f),
            placeholder = {
                Text("Type a message...")
            },
            shape = RoundedCornerShape(20.dp), // 🔥 rounded look
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF4CAF50),
                unfocusedBorderColor = Color.LightGray,
                cursorColor = Color(0xFF4CAF50)
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.width(8.dp))

        // 📤 Send Button
        IconButton(
            onClick = onSendClick
        ) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Send",
                tint = Color(0xFF4CAF50)
            )
        }
    }
}