package com.example.cineapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ReserveButton(
    showtimeId: String,
    onReserve: (String) -> Unit
) {
    Button(
        onClick = { onReserve(showtimeId) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107))
    ) {
        Icon(Icons.Default.Movie, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Réserver maintenant")
    }
}

