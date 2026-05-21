package com.example.cineapp.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cineapp.R
import com.example.cineapp.model.Showtime
import com.example.cineapp.viewmodel.MovieViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShowtimeItemWithTitle(
    showtime: Showtime,
    movieViewModel: MovieViewModel = viewModel(),
    onDeleteClick: (() -> Unit)? = null,
    onIsPastCalculated: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    var movieTitle by remember { mutableStateOf("Chargement...") }
    var runtime by remember { mutableIntStateOf(-1) }
    var showMessage by remember { mutableStateOf(false) }

    val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    LaunchedEffect(showtime.movieId) {
        movieTitle = movieViewModel.getMovieTitleById(showtime.movieId)
        runtime = movieViewModel.getMovieRuntimeById(showtime.movieId)
    }

    if (runtime == -1) return

    val start = LocalDateTime.parse("${showtime.date} ${showtime.time}", dateTimeFormatter)
    val showtimeEnd = start.plusMinutes(runtime.toLong())
    val isPast = showtimeEnd.isBefore(LocalDateTime.now())

    LaunchedEffect(isPast) {
        onIsPastCalculated?.invoke(isPast)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (isPast) {
                    showMessage = true
                } else {
                    onClick?.invoke()   // ✅ ajout du onClick pour QR Code
                }
            },
        colors = CardDefaults.cardColors(
            containerColor = if (isPast) Color(0xFFFFCDD2) else Color(0xFFF9F9F9)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🎬 $movieTitle", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("📅 ${showtime.date} à 🕒 ${showtime.time}")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.chair),
                        contentDescription = "Icône siège",
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 8.dp)
                    )
                    Text("Siège(s) : ${showtime.seat}")
                }

                if (showMessage) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cette séance est terminée", color = Color.Red)
                }
            }

            onDeleteClick?.let {
                IconButton(
                    onClick = it,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Supprimer",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}
