package com.example.cineapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun BackArrowButton(
    navController: NavController,
    size: Dp = 36.dp,
    iconColor: Color = Color.White
) {
    Icon(
        imageVector = Icons.Filled.ArrowBack,
        contentDescription = "Retour",
        tint = iconColor,
        modifier = Modifier
            .padding(start = 16.dp, top = 90.dp)
            .size(size)
            .graphicsLayer {
                shadowElevation = 8f
                shape = androidx.compose.foundation.shape.GenericShape { _, _ -> } // no clipping
                clip = false
            }
            .clickable { navController.popBackStack() }
    )
}
