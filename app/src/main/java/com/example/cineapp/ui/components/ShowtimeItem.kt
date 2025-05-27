package com.example.cineapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cineapp.model.Showtime

@Composable
fun ShowtimeItem(showtime: Showtime) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Film ID : ${showtime.movieId}", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Date : ${showtime.date}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Heure : ${showtime.time}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
