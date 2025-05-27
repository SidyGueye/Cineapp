package com.example.cineapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "Accueil", Icons.Filled.Home)
    object MovieList : Screen("movies", "Films", Icons.Filled.List)
    object Tickets : Screen("tickets", "Réservations", Icons.Filled.ConfirmationNumber)
}
