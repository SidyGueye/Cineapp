package com.example.cineapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineapp.data.SupabaseClient
import com.example.cineapp.data.SupabaseClient.supabase
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.query.FilterOperator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class ReservationViewModel : ViewModel() {

    private val _reservationStatus = MutableStateFlow<String?>(null)
    val reservationStatus: StateFlow<String?> = _reservationStatus



    fun reserve(movieId: Int, date: String, time: String, seats: List<String>) {
        val userId = SupabaseClient.supabase.gotrue.currentUserOrNull()?.id
        if (userId == null) {
            _reservationStatus.value = "Erreur : utilisateur non connecté"
            return
        }

        val seatString = seats.joinToString(", ")

        viewModelScope.launch {
            try {
                SupabaseClient.supabase.postgrest["showtimes"].insert(
                    buildJsonObject {
                        put("user_id", userId)
                        put("movie_id", movieId)
                        put("date", date)
                        put("time", time)
                        put("seat", seatString)
                    }
                )

                _reservationStatus.value = "Réservation confirmée !"

            } catch (e: Exception) {
                _reservationStatus.value = "Erreur lors de la réservation : ${e.message}"
            }
        }
    }


    fun resetStatus() {
        _reservationStatus.value = null
    }

    fun fetchOccupiedSeats(movieId: Int, date: String, time: String, onResult: (List<Pair<Int, Int>>) -> Unit) {
        viewModelScope.launch {
            try {
                val response = supabase.postgrest["showtimes"]
                    .select {
                        filter("movie_id", FilterOperator.EQ, movieId)
                        filter("date", FilterOperator.EQ, date)
                        filter("time", FilterOperator.EQ, time)
                    }

                val data = response.body?.jsonArray?.flatMap { jsonElement ->
                    val obj = jsonElement.jsonObject
                    //val seatList = obj["seat"]?.jsonPrimitive?.content?.split(",") ?: emptyList()
                    val seatList = obj["seat"]?.jsonPrimitive?.content?.split(",\\s*".toRegex()) ?: emptyList()


                    seatList.mapNotNull { seatStr ->
                        val parts = seatStr.split("-")
                        if (parts.size == 2) {
                            val row = parts[0].toIntOrNull()
                            val col = parts[1].toIntOrNull()
                            if (row != null && col != null) Pair(row, col) else null
                        } else null
                    }
                } ?: emptyList()

                onResult(data)
            } catch (e: Exception) {
                onResult(emptyList())
            }
        }
    }

}
