package com.example.cineapp.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.cineapp.api.RetrofitClient
import com.example.cineapp.model.CastMember
import com.example.cineapp.model.Movie
import com.example.cineapp.ui.components.BackArrowButton
import com.example.cineapp.viewmodel.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate


fun formatRuntime(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return "${hours}h ${remainingMinutes}min"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MovieDetailScreen(movie: Movie, navController: NavController) {
    val context = LocalContext.current
    val apiKey = "541ebe6a5d2e91d5f829369cdd9b63d6"
    val authViewModel: AuthViewModel = viewModel()

    var fullMovie by remember { mutableStateOf(movie) }
    var videoKey by remember { mutableStateOf<String?>(null) }
    var cast by remember { mutableStateOf<List<CastMember>>(emptyList()) }
    var showFullCast by remember { mutableStateOf(false) }

    val user by remember { mutableStateOf(authViewModel.currentUser) }

    val isReleased = try {
        val releaseDate = LocalDate.parse(movie.release_date)
        !releaseDate.isAfter(LocalDate.now())
    } catch (e: Exception) {
        true // Si la date est invalide, on suppose qu’il est sorti
    }

    LaunchedEffect(movie.id) {
        try {
            val detailsResponse = withContext(Dispatchers.IO) {
                RetrofitClient.api.getMovieDetails(movie.id, apiKey)
            }
            fullMovie = fullMovie.copy(runtime = detailsResponse.runtime)

            val videoResponse = withContext(Dispatchers.IO) {
                RetrofitClient.api.getMovieVideos(movie.id, apiKey)
            }
            videoKey = videoResponse.results.firstOrNull {
                it.site == "YouTube" && it.type == "Trailer"
            }?.key

            val creditsResponse = withContext(Dispatchers.IO) {
                RetrofitClient.api.getMovieCredits(movie.id, apiKey)
            }
            cast = creditsResponse.cast

        } catch (_: Exception) {
        }
    }
    // BackArrowButton(navController = navController)


    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter("https://image.tmdb.org/t/p/w780${fullMovie.backdrop_path}"),
                contentDescription = fullMovie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black),
                            startY = 150f
                        )
                    )
            )
            BackArrowButton(
                navController = navController,
                iconColor = Color.White
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = fullMovie.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Date de sortie : ${fullMovie.release_date}", color = Color.White)
                if (fullMovie.runtime != null) {
                    val formattedDuration = formatRuntime(fullMovie.runtime!!)
                    Text("Durée : $formattedDuration", color = Color.White)
                }

                Text(
                    "⭐ ${fullMovie.vote_average} (${fullMovie.vote_count} votes)",
                    color = Color.White
                )
            }
        }

        // Scrollable Info Card
// Scrollable Info Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {

                    // 🎭 Casting
                    if (cast.isNotEmpty()) {
                        Text(
                            text = if (showFullCast) "Casting complet" else "Distribution principale",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val displayedCast = if (showFullCast) cast else cast.take(5)
                        displayedCast.forEach {
                            Text("${it.name} — ${it.character}", fontSize = 15.sp)
                        }

                        if (cast.size > 5) {
                            TextButton(onClick = { showFullCast = !showFullCast }) {
                                Text(
                                    if (showFullCast) "Réduire" else "Voir tout le casting",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text(
                        text = "Synopsis",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = fullMovie.overview,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (videoKey != null) {
                            Button(
                                onClick = {
                                    val trailerUrl = "https://www.youtube.com/watch?v=$videoKey"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl))
                                    context.startActivity(intent)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 32.dp)
                            ) {
                                Text("Voir la bande-annonce")
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        if (isReleased) {
                            Button(
                                onClick = {
                                    if (user != null) {
                                        navController.navigate("showtime_list/${movie.id}")
                                    } else {
                                        navController.navigate("login?redirectTo=showtime_list/${movie.id}")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 32.dp)
                            ) {
                                Text("Réserver une séance 🎟️")
                            }
                        } else {
                            Text(
                                "Ce film n’est pas encore sorti",
                                color = Color.Red,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
