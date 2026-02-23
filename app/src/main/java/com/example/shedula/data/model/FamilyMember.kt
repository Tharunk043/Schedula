package com.example.shedula.data.model

data class FamilyMember(
    val id: String,
    val name: String,
    val relation: String,        // renamed from relationship
    val age: Int,                // added because UI uses age
    val initials: String         // renamed from imageInitials
)