package com.example.cineapp.ui.screens

import android.content.Intent
import android.net.Uri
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
import com.example.cineapp.viewmodel.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MovieDetailScreen(movie: Movie, navController: NavController)
 {
    val context = LocalContext.current
    val apiKey = "541ebe6a5d2e91d5f829369cdd9b63d6"
    val authViewModel: AuthViewModel = viewModel()


    var videoKey by remember { mutableStateOf<String?>(null) }
    var cast by remember { mutableStateOf<List<CastMember>>(emptyList()) }
    var showFullCast by remember { mutableStateOf(false) }

     val user by remember { mutableStateOf(authViewModel.currentUser) }


     LaunchedEffect(movie.id) {
        try {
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

    Column(modifier = Modifier.fillMaxSize()) {
        // Image de couverture avec overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)

        ) {
            Image(
                painter = rememberAsyncImagePainter("https://image.tmdb.org/t/p/w780${movie.backdrop_path}"),
                contentDescription = movie.title,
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

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = movie.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Date de sortie : ${movie.release_date}", color = Color.White)
                Text("⭐ ${movie.vote_average} (${movie.vote_count} votes)", color = Color.White)
            }
        }

        // Scrollable Info Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    if (cast.isNotEmpty()) {
                        Text(
                            text = if (showFullCast) "Casting complet :" else "Casting :",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val displayedCast = if (showFullCast) cast else cast.take(5)
                        displayedCast.forEach {
                            Text("• ${it.name} (${it.character})")
                        }

                        if (cast.size > 5) {
                            TextButton(onClick = { showFullCast = !showFullCast }) {
                                Text(if (showFullCast) "Réduire" else "Voir tout le casting")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Text(
                        text = movie.overview,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (videoKey != null) {
                        Button(
                            onClick = {
                                val trailerUrl = "https://www.youtube.com/watch?v=$videoKey"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Voir la bande-annonce")
                        }
                    }
                    Button(
                        onClick = {
                            if (user != null) {
                                navController.navigate("showtime_list/${movie.id}")
                            } else {
                                navController.navigate("login")
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Voir les séances disponibles")
                    }


                }
            }
        }
    }
}
