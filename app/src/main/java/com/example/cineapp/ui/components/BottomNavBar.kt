package com.example.cineapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.cineapp.ui.navigation.Screen
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight

@Composable
fun BottomNavBar(navController: NavController) {
    val screens = listOf(Screen.Home, Screen.MovieList, Screen.Tickets)
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            //.padding(bottom = 8.dp) //  Élève légèrement la barre
            .background(Color.Transparent)
    ) {
        Surface(
            modifier = Modifier

                .background(Color.Transparent)

                .fillMaxWidth()
                .height(72.dp),


            color = Color.DarkGray.copy(alpha = 1f),
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = (-4).dp)
                    .padding(horizontal = 16.dp),


                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                screens.forEach { screen ->
                    val selected = currentRoute == screen.route

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable {
                                if (!selected) {
                                    navController.navigate(screen.route) {
                                        popUpTo(0) { inclusive = false }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                            .padding(vertical = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (selected) 44.dp else 40.dp)
                                .clip(CircleShape)

                                .then(
                                    if (selected) Modifier.background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFFEF5350), Color(0xFFE53935))
                                        )
                                    ) else Modifier.background(Color.Transparent)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.label,
                                tint = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(24.dp)

                            )
                        }

                        Text(
                            text = screen.label,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}
