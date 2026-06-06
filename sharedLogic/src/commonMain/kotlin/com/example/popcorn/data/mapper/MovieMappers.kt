package com.example.popcorn.data.mapper

import com.example.popcorn.ApiConfig
import com.example.popcorn.data.remote.dto.GenreDto
import com.example.popcorn.data.remote.dto.MovieDetailsDto
import com.example.popcorn.data.remote.dto.MovieDto
import com.example.popcorn.domain.model.Genre
import com.example.popcorn.domain.model.Movie
import com.example.popcorn.domain.model.MovieDetails

private fun posterUrl(path: String?): String? =
    path?.takeIf { it.isNotBlank() }?.let { ApiConfig.IMAGE_BASE_URL + it }

private fun backdropUrl(path: String?): String? =
    path?.takeIf { it.isNotBlank() }?.let { ApiConfig.BACKDROP_BASE_URL + it }

fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    title = title.ifBlank { originalTitle },
    overview = overview,
    posterUrl = posterUrl(posterPath),
    backdropUrl = backdropUrl(backdropPath),
    releaseDate = releaseDate.orEmpty(),
    voteAverage = voteAverage,
    popularity = popularity
)

fun GenreDto.toDomain(): Genre = Genre(id = id, name = name)

fun MovieDetailsDto.toDomain(): MovieDetails = MovieDetails(
    id = id,
    title = title.ifBlank { originalTitle },
    overview = overview,
    posterUrl = posterUrl(posterPath),
    backdropUrl = backdropUrl(backdropPath) ?: posterUrl(posterPath),
    releaseDate = releaseDate.orEmpty(),
    runtimeMinutes = runtime,
    voteAverage = voteAverage,
    voteCount = voteCount,
    popularity = popularity,
    originalLanguage = originalLanguage,
    tagline = tagline,
    genres = genres.map { it.toDomain() }
)
