package com.example.cineapp.ui.screens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.cineapp.R
import com.example.cineapp.ui.components.BackArrowButton
import com.example.cineapp.ui.components.TransparentSearchBar
import com.example.cineapp.ui.components.BottomNavBar
import com.example.cineapp.ui.screens.auth.LoginScreen
import com.example.cineapp.viewmodel.AuthViewModel
import com.example.cineapp.viewmodel.ReservationViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import kotlin.random.Random

@SuppressLint("DefaultLocale")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShowtimeListScreen(
    movieId: String,
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    reservationViewModel: ReservationViewModel = viewModel()
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val status by reservationViewModel.reservationStatus.collectAsState()

    if (!isAuthenticated) {
        LoginScreen(
            navController = navController,
            authViewModel = authViewModel,
            onLoginSuccess = {
                navController.navigate("showtime_list/$movieId") {
                    popUpTo("login") { inclusive = true }
                }
            }
        )
        return
    }

    val randomShowtimes = remember(movieId) { generateSmartShowtimes(movieId) }

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) },
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 170.dp, bottom = 50.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    text = "Séances disponibles",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                randomShowtimes.forEach { (date, time) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable {
                                navController.navigate("select_seat/${movieId}/${date}/${time}")
                            },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("📅 Date", fontWeight = FontWeight.Medium, color = Color.Gray)
                                Text(date, fontSize = 16.sp, color = Color.Black)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("🕒 Heure", fontWeight = FontWeight.Medium, color = Color.Gray)
                                Text(time, fontSize = 16.sp, color = Color.Black)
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
                logoResId = R.drawable.logo_dark_transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.TopCenter)
            )

            BackArrowButton(
                navController = navController,
                iconColor = Color.Black,
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun generateSmartShowtimes(movieId: String): List<Pair<String, String>> {
    val today = LocalDate.now()
    val now = LocalTime.now()

    val allTimes = listOf(
        Pair("14:00", LocalTime.of(14, 0)),
        Pair("17:00", LocalTime.of(17, 0)),
        Pair("20:00", LocalTime.of(20, 0))
    )

    // 👉 Random spécifique par film (stable)
    val random = Random(movieId.hashCode())

    val showtimes = mutableListOf<Pair<String, String>>()

    // Générer pour aujourd'hui uniquement si horaires restants
    val validTimesToday = allTimes.filter { it.second.isAfter(now) }.map { it.first }
    if (validTimesToday.isNotEmpty()) {
        val todayDate = today.toString()
        validTimesToday.shuffled(random).take(1).forEach { time ->
            showtimes.add(Pair(todayDate, time))
        }
    }

    // Générer les 2 autres jours aléatoires
    repeat(2) {
        val randomDay = random.nextLong(1, 8)
        val randomDate = today.plusDays(randomDay).toString()
        val randomTime = listOf("14:00", "17:00", "20:00").random(random)
        showtimes.add(Pair(randomDate, randomTime))
    }

    return showtimes
}
