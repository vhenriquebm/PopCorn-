package com.example.popcorn.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.popcorn.di.DependencyContainer
import com.example.popcorn.domain.model.Genre
import com.example.popcorn.domain.model.MovieDetails
import com.example.popcorn.presentation.UiState
import com.example.popcorn.presentation.details.MovieDetailsViewModel
import com.example.popcorn.ui.PopCornColors
import kotlin.math.roundToInt

@Composable
fun MovieDetailsScreen(
    container: DependencyContainer,
    movieId: Int,
    onBack: () -> Unit
) {
    val viewModel: MovieDetailsViewModel = viewModel(
        factory = MovieDetailsViewModelFactory(container)
    )

    LaunchedEffect(movieId) {
        viewModel.load(movieId)
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    MovieDetailsContent(
        state = state,
        onBack = onBack,
        onRetry = { viewModel.load(movieId) }
    )
}

@Composable
private fun MovieDetailsContent(
    state: UiState<MovieDetails>,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PopCornColors.Background)
    ) {
        when (state) {
            is UiState.Loading -> CircularProgressIndicator(
                color = PopCornColors.Accent,
                modifier = Modifier.align(Alignment.Center)
            )

            is UiState.Error -> Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(state.message, color = Color(0xFF2C3E50))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PopCornColors.Accent,
                        contentColor = Color.White
                    )
                ) {
                    Text("Tentar novamente")
                }
            }

            is UiState.Success -> DetailsBody(details = state.data, onBack = onBack)
        }
    }
}

@Composable
private fun DetailsBody(details: MovieDetails, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            AsyncImage(
                model = details.backdropUrl ?: details.posterUrl,
                contentDescription = details.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(PopCornColors.Surface)
            )
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Text("‹", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PopCornColors.Surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = details.title,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            if (details.tagline.isNotBlank()) {
                Text(
                    text = details.tagline,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light
                )
            }

            if (details.genres.isNotEmpty()) {
                GenreChips(genres = details.genres)
            }

            Text(
                text = details.overview.ifBlank { "Sem descrição disponível." },
                color = Color.White,
                fontSize = 15.sp
            )

            StarsRow(rating = details.voteAverage)

            DetailRow("Nota média", "%.1f".format(details.voteAverage))
            DetailRow("Data de lançamento", details.releaseDate.ifBlank { "—" })
            DetailRow("Duração", details.runtimeMinutes?.let { "$it min" } ?: "—")
            DetailRow("Idioma original", details.originalLanguage.uppercase())
            DetailRow("Popularidade", "%.1f".format(details.popularity))
        }
    }
}

@Composable
private fun GenreChips(genres: List<Genre>) {
    LazyRow(
        contentPadding = PaddingValues(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(genres, key = { it.id }) { genre ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PopCornColors.Accent)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(genre.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun StarsRow(rating: Double) {
    // TMDB vote_average é 0..10; convertemos para 0..5 estrelas.
    val starsFilled = (rating / 2.0).roundToInt().coerceIn(0, 5)
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { i ->
            val filled = i < starsFilled
            Text(
                text = if (filled) "★" else "☆",
                color = PopCornColors.Accent,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFECF0F1)
@Composable
private fun DetailsPreview() {
    val details = MovieDetails(
        id = 1,
        title = "Filme Mock",
        overview = "Uma descrição interessante.",
        posterUrl = null,
        backdropUrl = null,
        releaseDate = "2026-01-15",
        runtimeMinutes = 124,
        voteAverage = 7.8,
        voteCount = 2400,
        popularity = 320.0,
        originalLanguage = "en",
        tagline = "A jornada começa.",
        genres = listOf(Genre(1, "Drama"), Genre(2, "Ação"))
    )
    MovieDetailsContent(
        state = UiState.Success(details),
        onBack = {},
        onRetry = {}
    )
}
