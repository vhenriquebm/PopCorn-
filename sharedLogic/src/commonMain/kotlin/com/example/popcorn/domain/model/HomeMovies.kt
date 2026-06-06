package com.example.popcorn.domain.model

data class HomeMovies(
    val popular: List<Movie>,
    val topRated: List<Movie>,
    val upcoming: List<Movie>,
    val nowPlaying: List<Movie>
)
