package com.example.popcorn.data.remote

import com.example.popcorn.ApiConfig
import com.example.popcorn.data.remote.dto.MovieDetailsDto
import com.example.popcorn.data.remote.dto.MoviesResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class MovieRemoteDataSource(
    private val httpClient: HttpClient,
    private val apiKey: String
) : MovieApi {

    override suspend fun getPopularMovies(): MoviesResponseDto =
        httpClient.get("${ApiConfig.BASE_URL}/movie/popular") {
            applyDefaults()
        }.body()

    override suspend fun getTopRatedMovies(): MoviesResponseDto =
        httpClient.get("${ApiConfig.BASE_URL}/movie/top_rated") {
            applyDefaults()
        }.body()

    override suspend fun getUpcomingMovies(): MoviesResponseDto =
        httpClient.get("${ApiConfig.BASE_URL}/movie/upcoming") {
            applyDefaults()
        }.body()

    override suspend fun getNowPlayingMovies(): MoviesResponseDto =
        httpClient.get("${ApiConfig.BASE_URL}/movie/now_playing") {
            applyDefaults()
        }.body()

    override suspend fun getMovieDetails(movieId: Int): MovieDetailsDto =
        httpClient.get("${ApiConfig.BASE_URL}/movie/$movieId") {
            parameter("api_key", apiKey)
            parameter("language", ApiConfig.DEFAULT_LANGUAGE)
        }.body()

    private fun io.ktor.client.request.HttpRequestBuilder.applyDefaults() {
        parameter("api_key", apiKey)
        parameter("language", ApiConfig.DEFAULT_LANGUAGE)
        parameter("page", 1)
    }
}
