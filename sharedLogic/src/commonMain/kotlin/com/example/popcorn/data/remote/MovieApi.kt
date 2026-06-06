package com.example.popcorn.data.remote

import com.example.popcorn.data.remote.dto.MovieDetailsDto
import com.example.popcorn.data.remote.dto.MoviesResponseDto

interface MovieApi {
    suspend fun getPopularMovies(): MoviesResponseDto
    suspend fun getTopRatedMovies(): MoviesResponseDto
    suspend fun getUpcomingMovies(): MoviesResponseDto
    suspend fun getNowPlayingMovies(): MoviesResponseDto
    suspend fun getMovieDetails(movieId: Int): MovieDetailsDto
}
