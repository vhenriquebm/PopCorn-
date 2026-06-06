package com.example.popcorn.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.popcorn.di.DependencyContainer
import com.example.popcorn.domain.model.HomeMovies
import com.example.popcorn.domain.model.Movie
import com.example.popcorn.presentation.UiState
import com.example.popcorn.presentation.home.HomeViewModel
import com.example.popcorn.ui.PopCornColors

@Composable
fun HomeScreen(
    container: DependencyContainer,
    onMovieClick: (Int) -> Unit
) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(container))
    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        onRetry = { viewModel.load() },
        onMovieClick = onMovieClick
    )
}

@Composable
private fun HomeContent(
    state: UiState<HomeMovies>,
    onRetry: () -> Unit,
    onMovieClick: (Int) -> Unit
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

            is UiState.Error -> ErrorView(
                message = state.message,
                onRetry = onRetry,
                modifier = Modifier.align(Alignment.Center)
            )

            is UiState.Success -> MovieSections(
                movies = state.data,
                onMovieClick = onMovieClick
            )
        }
    }
}

@Composable
private fun MovieSections(
    movies: HomeMovies,
    onMovieClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 48.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = "PopCorn",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = PopCornColors.Accent,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        item {
            MovieCarousel(
                title = "Popular Movies",
                movies = movies.popular,
                onMovieClick = onMovieClick
            )
        }
        item {
            MovieCarousel(
                title = "Top Rated Movies",
                movies = movies.topRated,
                onMovieClick = onMovieClick
            )
        }
        item {
            MovieCarousel(
                title = "Upcoming Movies",
                movies = movies.upcoming,
                onMovieClick = onMovieClick
            )
        }
        item {
            MovieCarousel(
                title = "Now Playing Movies",
                movies = movies.nowPlaying,
                onMovieClick = onMovieClick
            )
        }
    }
}

@Composable
private fun MovieCarousel(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF2C3E50),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(movies, key = { it.id }) { movie ->
                MovieCard(movie = movie, onClick = { onMovieClick(movie.id) })
            }
        }
    }
}

@Composable
private fun MovieCard(movie: Movie, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(140.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(PopCornColors.Surface)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2C3E50))
        )
        Text(
            text = movie.title,
            color = PopCornColors.OnSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2
        )
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = message,
            color = Color(0xFF2C3E50),
            fontWeight = FontWeight.Medium
        )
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
}

// Previews usam dados mockados (não consomem rede)
@Preview(showBackground = true, backgroundColor = 0xFFECF0F1)
@Composable
private fun HomeContentPreview() {
    val sample = Movie(
        id = 1,
        title = "Filme exemplo",
        overview = "",
        posterUrl = null,
        backdropUrl = null,
        releaseDate = "2026-01-01",
        voteAverage = 8.5,
        popularity = 100.0
    )
    val movies = HomeMovies(
        popular = List(5) { sample.copy(id = it) },
        topRated = List(5) { sample.copy(id = it + 10) },
        upcoming = List(5) { sample.copy(id = it + 20) },
        nowPlaying = List(5) { sample.copy(id = it + 30) }
    )
    HomeContent(
        state = UiState.Success(movies),
        onRetry = {},
        onMovieClick = {}
    )
}
