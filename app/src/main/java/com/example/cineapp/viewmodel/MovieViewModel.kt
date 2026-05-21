package com.example.cineapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineapp.api.RetrofitClient
import com.example.cineapp.model.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MovieViewModel : ViewModel() {

    private val apiKey = "541ebe6a5d2e91d5f829369cdd9b63d6"

    private val _nowPlaying = MutableStateFlow<List<Movie>>(emptyList())
    val nowPlaying: StateFlow<List<Movie>> = _nowPlaying

    private val _comingSoon = MutableStateFlow<List<Movie>>(emptyList())
    val comingSoon: StateFlow<List<Movie>> = _comingSoon

    private val _trending = MutableStateFlow<List<Movie>>(emptyList())
    val trending: StateFlow<List<Movie>> = _trending

    private var hasFetched = false

    fun fetchAll() {
        if (hasFetched) return  // Évite les doublons
        hasFetched = true
        fetchNowPlaying()
        fetchComingSoon()
        fetchTrending()
    }

    private fun fetchNowPlaying() {
        viewModelScope.launch {
            try {
                Log.d("MovieViewModel", " Chargement des films 'À l'affiche'...")
                val response = RetrofitClient.api.getNowPlaying(apiKey)
                _nowPlaying.value = response.results
                Log.d("MovieViewModel", " 'À l'affiche' récupérés (${response.results.size} films)")
            } catch (e: Exception) {
                Log.e("MovieViewModel", " Erreur récupération 'À l'affiche'", e)
            }
        }
    }

    private fun fetchComingSoon() {
        viewModelScope.launch {
            try {
                Log.d("MovieViewModel", " Chargement des films 'À venir'...")
                val response = RetrofitClient.api.getComingSoon(apiKey)
                _comingSoon.value = response.results
                Log.d("MovieViewModel", " 'À venir' récupérés (${response.results.size} films)")
            } catch (e: Exception) {
                Log.e("MovieViewModel", " Erreur récupération 'À venir'", e)
            }
        }
    }

    private fun fetchTrending() {
        viewModelScope.launch {
            try {
                Log.d("MovieViewModel", " Chargement des films 'Tendances'...")
                val response = RetrofitClient.api.getTrendingMovies(apiKey)
                _trending.value = response.results
                Log.d("MovieViewModel", " 'Tendances' récupérés (${response.results.size} films)")
            } catch (e: Exception) {
                Log.e("MovieViewModel", " Erreur récupération 'Tendances'", e)
            }
        }
    }

    suspend fun getMovieTitleById(id: Int): String {
        return try {
            val movie = RetrofitClient.api.getMovieDetails(id, apiKey)
            movie.title
        } catch (e: Exception) {
            "Titre inconnu"
        }
    }

    suspend fun getMovieRuntimeById(movieId: Int): Int {
        return try {
            val response = RetrofitClient.api.getMovieDetails(movieId, apiKey)
            response.runtime ?: 120 // valeur par défaut si null
        } catch (e: Exception) {
            120 // fallback en cas d’erreur
        }
    }


}
