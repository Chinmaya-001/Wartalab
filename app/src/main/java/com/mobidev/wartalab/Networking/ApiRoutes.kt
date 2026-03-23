package com.mobidev.wartalab.Networking

object ApiRoutes{
    val BaseUrl = "https://backend.mobidev.in" //"https://chatting-app-backend-hp1y.onrender.com" //"https://backend.mobidev.in"

    //val BaseUrl = "https://chatting-app-backend-hp1y.onrender.com"
    val AUTH_REGISTER = "${BaseUrl}/auth/register"

    val AUTH_LOGIN = "${BaseUrl}/auth/login"


    val ALL_USERS = "${BaseUrl}/users"

    val USER_BY_EMAIL = "${BaseUrl}/users/email"

    val USER_BY_ID = "${BaseUrl}/users"

    val UPDATE_USER = "${BaseUrl}/users/update"

    val USERS_BY_EMAIL = "${BaseUrl}/users/email-containing"



    val CHAT_SEND_MESSAGE = "${BaseUrl}/messages"

    val CHAT_HISTORY = "${BaseUrl}/messages" // GET /messages/{user1}/{user2}

    val RECENT_CHATS = "${BaseUrl}/messages/recent" // GET /messages/recent/{userId}

    val MARK_AS_READ = "${BaseUrl}/messages/read" // PUT /messages/read/{senderId}/{receiverId}

   // val WS_URL = "wss://chatting-app-backend-hp1y.onrender.com/ws/websocket"
   val WS_URL = "wss://backend.mobidev.in/ws/websocket"

}