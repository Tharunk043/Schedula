package com.example.shedula.data.model

enum class TicketStatus { OPEN, RESOLVED }

data class SupportTicket(
    val id: String,
    val ticketNumber: String,
    val title: String,
    val description: String,
    val status: TicketStatus,
    val createdDate: String
)
