package com.example.cineapp.model

import kotlinx.serialization.Serializable

@Serializable
data class ShowtimeInsert(
    val movie_id: Int,
    val date: String,
    val time: String
)
