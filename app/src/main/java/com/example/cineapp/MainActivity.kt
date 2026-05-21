package com.example.cineapp

import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.cineapp.model.Movie
import com.example.cineapp.ui.components.BottomNavBar
import com.example.cineapp.ui.screens.*
import com.example.cineapp.ui.screens.auth.LoginScreen
import com.example.cineapp.ui.screens.auth.RegisterScreen
import com.example.cineapp.ui.theme.CineAppTheme
import com.example.cineapp.viewmodel.AuthViewModel
import com.google.gson.Gson
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            CineAppTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()

                NavHost(navController = navController, startDestination = "splash") {

                    composable("splash") {
                        SplashScreen(
                            onNavigateToHome = {
                                navController.navigate("home") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("home") {
                        Scaffold(
                            bottomBar = { BottomNavBar(navController = navController) }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .navigationBarsPadding()
                            ) {
                                HomeScreen(
                                    onMovieClick = { movie ->
                                        val movieJson = Uri.encode(Gson().toJson(movie))
                                        navController.navigate("detail/$movieJson")
                                    },
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("movies") {
                        Scaffold(
                            bottomBar = { BottomNavBar(navController = navController) }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .navigationBarsPadding()
                            ) {
                                MovieListScreen(
                                    onMovieClick = { movie ->
                                        val movieJson = Uri.encode(Gson().toJson(movie))
                                        navController.navigate("detail/$movieJson")
                                    },
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("tickets") {
                        Scaffold(
                            bottomBar = { BottomNavBar(navController = navController) }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .navigationBarsPadding()
                            ) {
                                ReservedTicketsScreen(navController = navController)
                            }
                        }
                    }

                    composable(
                        "login?redirectTo={redirectTo}",
                        arguments = listOf(navArgument("redirectTo") {
                            type = NavType.StringType
                            defaultValue = "profile"
                            nullable = true
                        })
                    ) { backStackEntry ->
                        val redirectTo = backStackEntry.arguments?.getString("redirectTo")
                        LoginScreen(navController = navController, redirectTo = redirectTo)
                    }

                    composable("register") {
                        RegisterScreen(navController)
                    }

                    composable("profile") {
                        Scaffold(
                            bottomBar = { BottomNavBar(navController = navController) }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .navigationBarsPadding()
                            ) {
                                ProfileScreen(navController, authViewModel)
                            }
                        }
                    }

                    composable("showtime_list/{movieId}") {
                        val movieId = it.arguments?.getString("movieId") ?: return@composable
                        ShowtimeListScreen(movieId = movieId, navController = navController)
                    }

                    composable(
                        "detail/{movie}",
                        arguments = listOf(navArgument("movie") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val movieJson = backStackEntry.arguments?.getString("movie")
                        val movie = Gson().fromJson(movieJson, Movie::class.java)
                        MovieDetailScreen(movie = movie, navController = navController)
                    }

                    composable(
                        "select_seat/{movieId}/{date}/{time}",
                        arguments = listOf(
                            navArgument("movieId") { type = NavType.IntType },
                            navArgument("date") { type = NavType.StringType },
                            navArgument("time") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
                        val date = backStackEntry.arguments?.getString("date") ?: ""
                        val time = backStackEntry.arguments?.getString("time") ?: ""
                        SeatSelectionScreen(
                            navController = navController,
                            movieId = movieId,
                            date = date,
                            time = time,
                            reservationViewModel = viewModel(),

                        )
                    }
                    composable("search") {
                        Scaffold(
                            bottomBar = { BottomNavBar(navController = navController) }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .navigationBarsPadding()
                            ) {
                                SearchScreen(navController)
                            }
                        }
                    }





                }
            }
        }
    }
}
