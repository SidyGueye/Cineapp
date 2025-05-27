package com.example.cineapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.cineapp.model.Movie

@Composable
fun FeaturedMovieBanner(
    movie: Movie?,
    onBannerClick: (Movie) -> Unit = {},
    onReserveClick: () -> Unit = {}
) {
    movie?.let {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            // 🖼️ Bannière du film avec dégradé et bouton intégré
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clickable { onBannerClick(movie) }
            ) {
                // Image du film
                Image(
                    painter = rememberAsyncImagePainter("https://image.tmdb.org/t/p/w780${movie.poster_path}"),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dégradé haut / bas
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.1f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.6f)
                                )
                            )
                        )
                )

                // 🎟️ Bouton sur la bannière
                Button(
                    onClick = onReserveClick,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .height(50.dp)
                        .width(280.dp)
                        .align(Alignment.BottomCenter),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF5C518),
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = "Réserver",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Réserver maintenant",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                }
            }
        }
    }
}
