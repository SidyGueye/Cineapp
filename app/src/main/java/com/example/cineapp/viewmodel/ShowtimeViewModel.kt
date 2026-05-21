package com.example.cineapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineapp.data.SupabaseClient.supabase
import com.example.cineapp.model.Showtime
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.FilterOperator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.*

class ShowtimeViewModel : ViewModel() {

    private val _proposedShowtimes = MutableStateFlow<List<Showtime>>(emptyList())
    val proposedShowtimes: StateFlow<List<Showtime>> = _proposedShowtimes

    val reservedShowtimes = MutableStateFlow<List<Showtime>>(emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
/*
    fun generateTemporaryShowtimes(movieId: Int) {
        val randomDates = List(3) {
            val day = Random.nextInt(1, 8)
            val hour = listOf("14:00", "17:00", "20:00").random()
            Showtime(
                id = "", // pas encore inséré
                movieId = movieId,
                date = "2025-06-${String.format("%02d", day)}",
                time = hour
            )
        }
        _proposedShowtimes.value = randomDates
    }

    fun confirmShowtime(showtime: Showtime, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                supabase.postgrest["showtimes"].insert(
                    mapOf(
                        "movie_id" to showtime.movieId,
                        "date" to showtime.date,
                        "time" to showtime.time
                    )
                )
                onSuccess()
            } catch (e: Exception) {
                if (e.message?.contains("Serializer for class 'Any' is not found") == true) {
                    onSuccess()
                } else {
                    onError("Erreur : ${e.message}")
                }
            }
        }
    }
*/
    fun fetchReservedShowtimes(userId: String) {
        viewModelScope.launch {
            try {
                val response = supabase.postgrest["showtimes"]
                    .select { filter("user_id", FilterOperator.EQ, userId) }

                val data = response.body?.jsonArray?.map { jsonElement ->
                    val obj = jsonElement.jsonObject
                    Showtime(
                        id = obj["id"]?.jsonPrimitive?.content ?: "",
                        movieId = obj["movie_id"]?.jsonPrimitive?.int ?: 0,
                        date = obj["date"]?.jsonPrimitive?.content ?: "",
                        time = obj["time"]?.jsonPrimitive?.content ?: "",
                        seat = obj["seat"]?.jsonPrimitive?.content ?: ""

                    )
                } ?: emptyList()

                reservedShowtimes.value = data

            } catch (e: Exception) {
                _error.value = "Erreur lors du chargement des séances : ${e.message}"
            }
        }
    }

    fun deleteReservation(showtimeId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                supabase.postgrest["showtimes"]
                    .delete {
                        filter("id", FilterOperator.EQ, showtimeId)
                    }
                onSuccess()
            } catch (e: Exception) {
                onError("Erreur lors de la suppression : ${e.message}")
            }
        }
    }


}

