package com.example.popcorn.domain.repository

import com.example.popcorn.domain.model.HomeMovies
import com.example.popcorn.domain.model.Movie
import com.example.popcorn.domain.model.MovieDetails

interface MovieRepository {
    suspend fun getPopularMovies(): List<Movie>
    suspend fun getTopRatedMovies(): List<Movie>
    suspend fun getUpcomingMovies(): List<Movie>
    suspend fun getNowPlayingMovies(): List<Movie>
    suspend fun getHomeMovies(): HomeMovies
    suspend fun getMovieDetails(movieId: Int): MovieDetails
}
