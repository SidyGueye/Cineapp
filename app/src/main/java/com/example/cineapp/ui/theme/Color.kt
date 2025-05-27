package com.example.cineapp.ui.theme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val PrimaryBlue = Color(0xFF2D3153)  // Bleu foncé du logo
val Secondary = Color(0xFF1E213F)    // Plus foncé pour contrastes
val Background = Color(0xFFF4F6FB)   // Fond clair

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    secondary = Secondary,
    background = Background,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = PrimaryBlue,
)
