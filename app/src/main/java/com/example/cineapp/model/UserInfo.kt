package com.example.cineapp.model

import kotlinx.serialization.Serializable

@Serializable
data class UserInfo(
    val id: String,
    val nom: String,
    val prenom: String,
    val telephone: String,
    val email: String
)
