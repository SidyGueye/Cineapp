package com.example.cineapp

import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.*
import com.example.cineapp.model.Movie
import com.example.cineapp.ui.screens.*
import com.example.cineapp.ui.theme.CineAppTheme
import com.google.gson.Gson
import androidx.navigation.navArgument
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cineapp.ui.screens.auth.LoginScreen
import com.example.cineapp.ui.screens.auth.RegisterScreen
import com.example.cineapp.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CineAppTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "splash") {

                    // Splash screen
                    composable("splash") {
                        SplashScreen(
                            onNavigateToHome = {
                                navController.navigate("main") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    // Écran principal (barre de navigation + sous-pages)
                    composable("main") {
                        MainScreen(
                            onMovieClick = { movie ->
                                val movieJson = Uri.encode(Gson().toJson(movie))
                                navController.navigate("detail/$movieJson")
                            }
                        )
                    }
                    composable("login") {
                        LoginScreen(navController)
                    }
                    composable("register") {
                        RegisterScreen(navController)
                    }
                    composable("reserved") {
                        ReservedTicketsScreen(navController)
                    }
                    composable("profile") {
                        ProfileScreen(navController, viewModel())
                    }

                    composable("showtime_list/{movieId}") {
                        val movieId = it.arguments?.getString("movieId") ?: return@composable
                        ShowtimeListScreen(movieId, navController)
                    }

                    /*composable("showtime_detail/{showtimeId}") {
                        val showtimeId = it.arguments?.getString("showtimeId") ?: return@composable
                        ShowtimeDetailScreen(showtimeId, navController)
                    }*/


                    // Écran de détail du film
                    composable(
                        "detail/{movie}",
                        arguments = listOf(navArgument("movie") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val movieJson = backStackEntry.arguments?.getString("movie")
                        val movie = Gson().fromJson(movieJson, Movie::class.java)
                        MovieDetailScreen(movie = movie, navController = navController)
                    }
                }
            }
        }
    }
}
