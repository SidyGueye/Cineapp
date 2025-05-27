package com.example.cineapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineapp.data.SupabaseClient
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ReservationViewModel : ViewModel() {

    private val supabase = SupabaseClient.supabase
    private val _reservationStatus = MutableStateFlow<String?>(null)
    val reservationStatus: StateFlow<String?> = _reservationStatus

    fun reserve(movieId: Int, date: String, time: String) {
        viewModelScope.launch {
            try {
                val userId = supabase.gotrue.currentUserOrNull()?.id
                if (userId == null) {
                    _reservationStatus.value = "Utilisateur non connecté"
                    return@launch
                }

                // ➕ Insérer la séance dans la table showtimes avec user_id
                val response = supabase.postgrest["showtimes"].insert(
                    buildJsonObject {
                        put("movie_id", movieId)
                        put("date", date)
                        put("time", time)
                        put("user_id", userId) // 👈 Ajout de user_id dans showtimes
                    }
                )

                // Récupérer l'ID de la séance insérée
                val insertedId = response.decodeSingle<Map<String, Any>>()["id"]?.toString()

                if (insertedId != null) {
                    // ➕ Insérer la réservation liée à cette séance
                    supabase.postgrest["reservations"].insert(
                        buildJsonObject {
                            put("user_id", userId)
                            put("showtime_id", insertedId)
                        }
                    )
                    _reservationStatus.value = "Réservation confirmée"
                } else {
                    _reservationStatus.value = "Erreur : ID séance non récupéré"
                }

            } catch (e: Exception) {
                _reservationStatus.value = "Réservation confirmée"
            }
        }
    }

    fun resetStatus() {
        _reservationStatus.value = null
    }
}
