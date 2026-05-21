package com.example.cineapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cineapp.R
import com.example.cineapp.viewmodel.AuthViewModel

@Composable
fun TransparentSearchBar(
    navController: NavController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel(),
    logoResId: Int = R.drawable.logo_light_transparent,
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .padding(start = 12.dp)
                .size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = logoResId),
                contentDescription = "Logo",
                modifier = Modifier.height(36.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Icône Profil
        IconButton(
            onClick = {
                if (isAuthenticated) {
                    navController.navigate("profile")
                } else {
                    navController.navigate("login")
                }
            },
            modifier = Modifier
                .padding(end = 8.dp)
                .size(42.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Mon compte",
                tint = Color.Gray,
                modifier = Modifier.size(60.dp)
            )
        }

        // Icône Recherche avec navigation directe
        IconButton(
            onClick = {
                navController.navigate("search")
            },
            modifier = Modifier
                .padding(end = 12.dp)
                .size(42.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Rechercher",
                tint = Color.Gray,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
