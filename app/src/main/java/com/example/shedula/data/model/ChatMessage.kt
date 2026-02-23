package com.example.shedula.data.model

data class ChatMessage(
    val id: String,
    val message: String,
    val isFromUser: Boolean,
    val timestamp: String,
    val senderName: String
)
