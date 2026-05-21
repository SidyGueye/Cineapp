package com.example.cineapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cineapp.model.Movie
import com.example.cineapp.ui.components.MovieItem
import com.example.cineapp.ui.components.TransparentSearchBar
import com.example.cineapp.viewmodel.MovieViewModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.cineapp.R
import com.example.cineapp.viewmodel.AuthViewModel

@Composable
fun MovieListScreen(
    navController: NavController,
    movieViewModel: MovieViewModel = viewModel(),
    onMovieClick: (Movie) -> Unit = {}
) {
    LaunchedEffect(Unit) {
        movieViewModel.fetchAll()
    }

    val nowPlaying by movieViewModel.nowPlaying.collectAsState()
    val trending by movieViewModel.trending.collectAsState()
    val authViewModel: AuthViewModel = viewModel()

    val allMovies = (nowPlaying + trending).distinctBy { it.id }

    Box(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(0.40f)
                .background(Color.White)
                .zIndex(-1f)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(0.40f)
                .padding(top = 64.dp, bottom = 50.dp),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(3) }) {
                Text(
                    text = "À l'affiche",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 150.dp, bottom = 20.dp),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(allMovies) { movie ->
                MovieItem(movie = movie, onClick = onMovieClick)
            }

            item(span = { GridItemSpan(3) }) {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        TransparentSearchBar(
            navController = navController,
            logoResId = R.drawable.logo_dark_transparent,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
    }
}
