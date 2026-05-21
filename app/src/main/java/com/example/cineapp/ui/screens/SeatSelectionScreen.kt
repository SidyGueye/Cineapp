package com.example.cineapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.cineapp.R
import com.example.cineapp.ui.components.BackArrowButton
import com.example.cineapp.ui.components.BottomNavBar
import com.example.cineapp.viewmodel.ReservationViewModel
import kotlinx.coroutines.delay

@Composable
fun SeatSelectionScreen(
    navController: NavController,
    movieId: Int,
    date: String,
    time: String,
    reservationViewModel: ReservationViewModel
) {
    val seatRows = 8
    val seatColumns = 12
    val selectedSeats = remember { mutableStateListOf<Pair<Int, Int>>() }
    val occupiedSeats = remember { mutableStateListOf<Pair<Int, Int>>() }
    val reservationStatus by reservationViewModel.reservationStatus.collectAsState()
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        reservationViewModel.fetchOccupiedSeats(movieId, date, time) { seats ->
            occupiedSeats.clear()
            occupiedSeats.addAll(seats)
        }
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo_dark_transparent),
                contentDescription = "Logo",
                modifier = Modifier.height(100.dp).padding(top = 12.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BackArrowButton(navController = navController, iconColor = Color.Black)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Sélectionnez vos sièges", style = MaterialTheme.typography.headlineSmall)


            Spacer(modifier = Modifier.height(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                for (row in 0 until seatRows) {
                    Row(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        for (col in 0 until seatColumns) {
                            val seat = Pair(row, col)
                            val isSelected = seat in selectedSeats
                            val isOccupied = seat in occupiedSeats

                            val imageRes = when {
                                isOccupied -> R.drawable.chairoccupied
                                isSelected -> R.drawable.chairselect
                                else -> R.drawable.chair
                            }

                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = "Siège",
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(2.dp)
                                    .clickable(enabled = !isOccupied) {
                                        if (isSelected) {
                                            selectedSeats.remove(seat)
                                        } else {
                                            selectedSeats.add(seat)
                                        }
                                        showError = false
                                    }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.chair),
                        contentDescription = "Disponible",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Disponible", style = MaterialTheme.typography.bodySmall)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.chairselect),
                        contentDescription = "Sélectionné",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sélectionné", style = MaterialTheme.typography.bodySmall)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.chairoccupied),
                        contentDescription = "Occupé",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Occupé", style = MaterialTheme.typography.bodySmall)
                }
            }


            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (selectedSeats.isEmpty()) {
                        showError = true
                    } else {
                        reservationViewModel.reserve(
                            movieId = movieId,
                            date = date,
                            time = time,
                            seats = selectedSeats.map { "${it.first}-${it.second}" }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Text("Confirmer la réservation")
            }

            if (showError) {
                Text(
                    text = "Veuillez sélectionner au moins un siège.",
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            reservationStatus?.let { message ->
                LaunchedEffect(message) {
                    if (message.contains("confirmée")) {
                        delay(3000)
                        navController.popBackStack()
                        reservationViewModel.resetStatus()
                    }
                }
                Text(
                    text = message,
                    color = if (message.contains("Erreur")) Color.Red else Color(0xFF2E7D32),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
