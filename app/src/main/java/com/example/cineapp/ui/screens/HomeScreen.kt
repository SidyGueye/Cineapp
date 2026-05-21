package com.example.cineapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cineapp.model.Movie
import com.example.cineapp.ui.components.*
import com.example.cineapp.viewmodel.MovieViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.zIndex
import com.example.cineapp.R
import com.example.cineapp.viewmodel.AuthViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(

    navController: NavController,
    movieViewModel: MovieViewModel = viewModel(),
    onMovieClick: (Movie) -> Unit
) {
    LaunchedEffect(Unit) { movieViewModel.fetchAll() }



    val nowPlaying by movieViewModel.nowPlaying.collectAsState()
    val comingSoon by movieViewModel.comingSoon.collectAsState()
    val trending by movieViewModel.trending.collectAsState()
    val authViewModel: AuthViewModel = viewModel()


    val latestMovie = nowPlaying
        .filter { it.release_date.isNotBlank() }
        .mapNotNull {
            try {
                it to LocalDate.parse(it.release_date, DateTimeFormatter.ISO_DATE)
            } catch (e: Exception) {
                null
            }
        }
        .maxByOrNull { it.second }
        ?.first

    val filteredComingSoon = comingSoon.filter {
        try {
            val releaseDate = LocalDate.parse(it.release_date, DateTimeFormatter.ISO_DATE)
            releaseDate.isAfter(LocalDate.now())
        } catch (e: Exception) {
            false
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                //.offset(y = (-30).dp)
                .aspectRatio(0.44f)
                /*
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White, Color.Black)
                    )
                )*/
                .background(Color.White)

                .zIndex(-1f)
        ) {
            item {
                FeaturedMovieBanner(
                    movie = latestMovie,
                    onBannerClick = { onMovieClick(it) },
                    onReserveClick = {
                        latestMovie?.let {
                            navController.navigate("showtime_list/${it.id}")
                        }
                    }
                )
            }


            item {
                SectionTitle("Tendance", Modifier.padding(16.dp), MaterialTheme.typography.headlineSmall.fontSize, FontWeight.Bold)
                MovieCarousel(movies = trending, onMovieClick = onMovieClick)
            }

            item {
                SectionTitle("À l'affiche", Modifier.padding(16.dp), MaterialTheme.typography.headlineSmall.fontSize, FontWeight.Bold)
                MovieCarousel(movies = nowPlaying, onMovieClick = onMovieClick)
            }

            item {
                SectionTitle("À venir", Modifier.padding(16.dp), MaterialTheme.typography.headlineSmall.fontSize, FontWeight.Bold)
                MovieCarousel(movies = filteredComingSoon, onMovieClick = onMovieClick)
            }
            /*
            item {
                SectionTitle("À venir", Modifier.padding(16.dp), MaterialTheme.typography.headlineSmall.fontSize, FontWeight.Bold)
                MovieCarousel(movies = comingSoon, onMovieClick = onMovieClick)

            }*/

            item {
                Spacer(modifier = Modifier.height(96.dp))
            }


        }

        TransparentSearchBar(

            navController = navController,
            logoResId = R.drawable.logo_light_transparent,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                //.systemBarsPadding()

        )
    }
}
