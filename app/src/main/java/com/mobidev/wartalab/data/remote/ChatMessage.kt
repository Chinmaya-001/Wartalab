package com.mobidev.wartalab.data.remote

data class ChatMessage (
    var senderId: String,
    var receiverId: String,
    var content: String,
)