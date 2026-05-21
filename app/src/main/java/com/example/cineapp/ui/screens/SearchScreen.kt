package com.example.cineapp.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cineapp.model.Movie
import com.example.cineapp.ui.components.MovieItem
import com.example.cineapp.ui.components.TransparentSearchBar
import com.example.cineapp.viewmodel.MovieViewModel
import com.example.cineapp.R
import com.example.cineapp.ui.components.BackArrowButton
import com.example.cineapp.viewmodel.AuthViewModel
import com.google.gson.Gson

@Composable
fun SearchScreen(
    navController: NavController,
    movieViewModel: MovieViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
) {
    LaunchedEffect(Unit) {
        movieViewModel.fetchAll()
    }

    val nowPlaying by movieViewModel.nowPlaying.collectAsState()
    val trending by movieViewModel.trending.collectAsState()
    val comingSoon by movieViewModel.comingSoon.collectAsState()

    val allMovies = (nowPlaying + trending + comingSoon).distinctBy { it.id }

    var query by remember { mutableStateOf("") }

    val filteredMovies = if (query.isBlank()) {
        emptyList()
    } else {
        allMovies.filter { it.title.contains(query, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BackArrowButton(
            navController = navController,
            iconColor = Color.Black,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 110.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Rechercher un film") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (query.isNotBlank()) {
                if (filteredMovies.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucun film trouvé",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredMovies) { movie ->

                            MovieItem(
                                movie = movie,
                                onClick = {
                                    val movieJson = Uri.encode(Gson().toJson(movie))
                                    navController.navigate("detail/$movieJson")
                                }
                            )
                        }
                    }
                }
            }
        }

        TransparentSearchBar(
            navController = navController,
            logoResId = R.drawable.logo_dark_transparent,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.TopCenter)
        )


    }
}
