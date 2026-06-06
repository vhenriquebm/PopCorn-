package com.example.popcorn.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(container))
    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeContent(
        state = state,
        onRetry = { viewModel.load() },
        onMovieClick = onMovieClick,
        modifier = modifier
    )
}

@Composable
private fun HomeContent(
    state: UiState<HomeMovies>,
    onRetry: () -> Unit,
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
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
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(36.dp)
    ) {
        item { HomeHeader() }

        if (movies.popular.isNotEmpty()) {
            item {
                HeroCarousel(
                    movies = movies.popular.take(5),
                    onMovieClick = onMovieClick
                )
            }
        }

        item {
            MovieCarousel(
                title = "Em alta",
                movies = movies.popular,
                onMovieClick = onMovieClick
            )
        }
        item {
            MovieCarousel(
                title = "Aclamados pela crítica",
                movies = movies.topRated,
                onMovieClick = onMovieClick
            )
        }
        item {
            MovieCarousel(
                title = "Em breve",
                movies = movies.upcoming,
                onMovieClick = onMovieClick
            )
        }
        item {
            MovieCarousel(
                title = "Agora nos cinemas",
                movies = movies.nowPlaying,
                onMovieClick = onMovieClick
            )
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "POPCORN",
            color = PopCornColors.Accent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Filled.Movie,
            contentDescription = null,
            tint = PopCornColors.Accent,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(PopCornColors.Surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "Perfil",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun HeroCarousel(
    movies: List<Movie>,
    onMovieClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Destaques",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(movies, key = { it.id }) { movie ->
                HeroCard(movie = movie, onClick = { onMovieClick(movie.id) })
            }
        }
    }
}

@Composable
private fun HeroCard(movie: Movie, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(360.dp)
            .aspectRatio(16f / 9f)
            .shadow(12.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(PopCornColors.Surface)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = movie.backdropUrl ?: movie.posterUrl,
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.18f),
                            Color.Black.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "FILME EM DESTAQUE",
                color = PopCornColors.Accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Popular  •  Assista agora",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Ver todos",
                color = Color.White.copy(alpha = 0.48f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(movies, key = { it.id }) { movie ->
                MovieCard(movie = movie, onClick = { onMovieClick(movie.id) })
            }
        }
    }
}

@Composable
private fun MovieCard(movie: Movie, onClick: () -> Unit) {
    AsyncImage(
        model = movie.posterUrl ?: movie.backdropUrl,
        contentDescription = movie.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .width(116.dp)
            .height(174.dp)
            .shadow(7.dp, RoundedCornerShape(7.dp))
            .clip(RoundedCornerShape(7.dp))
            .background(PopCornColors.Surface)
            .clickable(onClick = onClick)
    )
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
            color = Color.White,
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

@Preview(showBackground = true, backgroundColor = 0xFF000000)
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
