package com.example.cineapp.ui.components
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.material3.Text


@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = MaterialTheme.typography.titleLarge.fontSize,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize = fontSize,
            fontWeight = fontWeight
        ),
        modifier = modifier
    )
}
