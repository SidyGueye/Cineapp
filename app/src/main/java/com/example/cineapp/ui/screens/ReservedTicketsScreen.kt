package com.example.cineapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.cineapp.viewmodel.AuthViewModel
import com.example.cineapp.viewmodel.ShowtimeViewModel
import com.example.cineapp.ui.components.ShowtimeItemWithTitle
import com.example.cineapp.ui.components.TransparentSearchBar
import com.example.cineapp.ui.screens.auth.LoginScreen
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReservedTicketsScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    showtimeViewModel: ShowtimeViewModel = viewModel()
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val reservedShowtimes by showtimeViewModel.reservedShowtimes.collectAsState()
    val scope = rememberCoroutineScope()

    val currentUserId = authViewModel.getUserId()

    var showDialog by remember { mutableStateOf(false) }
    var showtimeToDelete by remember { mutableStateOf<String?>(null) }
    var isPastForDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentUserId) {
        if (currentUserId != null) {
            showtimeViewModel.fetchReservedShowtimes(currentUserId)
        }
    }

    if (!isAuthenticated) {
        LoginScreen(navController = navController, authViewModel = authViewModel)
        return
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TransparentSearchBar(
                navController = navController,
                logoResId = R.drawable.logo_dark_transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Mes séances réservées",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Black,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 24.dp)
            )

            if (reservedShowtimes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune séance réservée.",
                        color = Color.Gray,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(reservedShowtimes) { showtime ->
                        var isPast by remember { mutableStateOf(false) }

                        ShowtimeItemWithTitle(
                            showtime = showtime,
                            onDeleteClick = {
                                showtimeToDelete = showtime.id
                                isPastForDialog = isPast
                                showDialog = true
                            },
                            onIsPastCalculated = { calculated ->
                                isPast = calculated
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    scope.launch {
                        showtimeToDelete?.let { id ->
                            showtimeViewModel.deleteReservation(
                                id,
                                onSuccess = {
                                    currentUserId?.let { showtimeViewModel.fetchReservedShowtimes(it) }
                                },
                                onError = { }
                            )
                        }
                    }
                }) {
                    Text("Oui")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Non")
                }
            },
            title = { Text("Confirmation") },
            text = {
                Text(
                    if (isPastForDialog)
                        "Voulez-vous supprimer ce ticket ?"
                    else
                        "Voulez-vous annuler votre réservation ?"
                )
            }
        )
    }
}
