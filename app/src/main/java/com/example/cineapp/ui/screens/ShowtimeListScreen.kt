package com.example.cineapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cineapp.viewmodel.ReservationViewModel
import com.example.cineapp.viewmodel.AuthViewModel
import com.example.cineapp.ui.components.TransparentSearchBar
import com.example.cineapp.ui.screens.auth.LoginScreen
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun ShowtimeListScreen(
    movieId: String,
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    reservationViewModel: ReservationViewModel = viewModel()
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val status by reservationViewModel.reservationStatus.collectAsState()

    // Si l’utilisateur n’est pas connecté, affiche l’écran de login
    if (!isAuthenticated) {
        LoginScreen(
            navController = navController,
            authViewModel = authViewModel,
            onLoginSuccess = {
                navController.navigate("home") {
                    popUpTo("showtime_list/{$movieId}") { inclusive = true }
                }
            }
        )
        return
    }

    val randomShowtimes = remember {
        List(3) {
            val day = Random.nextInt(1, 8)
            val hour = listOf("14:00", "17:00", "20:00").random()
            Pair("2025-05-${String.format("%02d", day)}", hour)
        }
    }

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(0.40f)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.LightGray, Color.White)
                        )
                    )
                    .zIndex(-1f)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 64.dp, bottom = 50.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    text = "Séances disponibles",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp,
                    modifier = Modifier.padding(top = 50.dp, bottom = 20.dp)
                )

                randomShowtimes.forEach { (date, time) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                reservationViewModel.reserve(
                                    movieId = movieId.toInt(),
                                    date = date,
                                    time = time
                                )
                            },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Date", fontWeight = FontWeight.Medium, color = Color.Gray)
                                Text(date, fontSize = 16.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Heure", fontWeight = FontWeight.Medium, color = Color.Gray)
                                Text(time, fontSize = 16.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                status?.let {
                    Text(
                        text = it,
                        color = if (it.contains("Erreur")) Color.Red else Color(0xFF2E7D32),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    LaunchedEffect(Unit) {
                        delay(3000)
                        reservationViewModel.resetStatus()
                    }
                }
            }

            TransparentSearchBar(
                navController = navController,
                onSearchClicked = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.TopCenter)
            )
        }
    }
}
