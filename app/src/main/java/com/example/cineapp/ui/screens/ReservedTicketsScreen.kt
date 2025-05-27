package com.example.cineapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cineapp.viewmodel.AuthViewModel
import com.example.cineapp.viewmodel.ShowtimeViewModel
import com.example.cineapp.ui.components.ShowtimeItem
import com.example.cineapp.ui.components.TransparentSearchBar
import com.example.cineapp.ui.screens.auth.LoginScreen

@Composable
fun ReservedTicketsScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    showtimeViewModel: ShowtimeViewModel = viewModel()
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val reservedShowtimes by showtimeViewModel.reservedShowtimes.collectAsState()

    val currentUserId = authViewModel.getUserId()

    LaunchedEffect(currentUserId) {
        if (currentUserId != null) {
            showtimeViewModel.fetchReservedShowtimes(currentUserId)
        }
    }

    if (!isAuthenticated) {
        LoginScreen(navController = navController, authViewModel = authViewModel)
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {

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
                .padding(top = 64.dp, bottom = 50.dp)
        ) {
            Text(
                text = "Mes séances réservées",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Black,
                modifier = Modifier.padding(top = 50.dp, bottom = 20.dp, start = 16.dp),
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold
            )

            if (reservedShowtimes.isEmpty()) {
                Text(
                    text = "Aucune séance réservée.",
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reservedShowtimes) { showtime ->
                        ShowtimeItem(showtime)
                    }
                }
            }
        }

        TransparentSearchBar(
            navController = navController,
            onSearchClicked = {  },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        )
    }
}
