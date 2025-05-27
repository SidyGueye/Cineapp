package com.example.cineapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cineapp.model.Movie
import com.example.cineapp.ui.components.BottomNavBar
import com.example.cineapp.ui.screens.auth.LoginScreen
import com.example.cineapp.ui.screens.auth.RegisterScreen
import com.example.cineapp.ui.screens.HomeScreen
import com.example.cineapp.viewmodel.AuthViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreen(onMovieClick: (Movie) -> Unit) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()


    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = "home") {
                composable("home") {
                    HomeScreen(
                        onMovieClick = onMovieClick,
                        navController = navController
                    )
                }
                composable("movies") {
                    MovieListScreen(
                        onMovieClick = onMovieClick,
                        navController = navController
                    )
                }
                composable("tickets") {
                    ReservedTicketsScreen(navController = navController)
                }
                composable("login") {
                    LoginScreen(navController = navController)
                }
                composable("register") {
                    RegisterScreen(navController = navController)
                }
                composable("profile") {
                    ProfileScreen(navController, viewModel())
                }
            }
        }
    }
}
