package com.example.cineapp.model

data class CreditsResponse(
    val cast: List<CastMember>
)

data class CastMember(
    val name: String,
    val character: String
)
