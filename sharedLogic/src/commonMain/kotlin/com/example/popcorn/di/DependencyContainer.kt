package com.example.popcorn.di

import com.example.popcorn.data.remote.MovieRemoteDataSource
import com.example.popcorn.data.remote.createHttpClient
import com.example.popcorn.data.repository.MovieRepositoryImpl
import com.example.popcorn.domain.repository.MovieRepository
import com.example.popcorn.domain.usecase.GetHomeMoviesUseCase
import com.example.popcorn.domain.usecase.GetMovieDetailsUseCase
import com.example.popcorn.presentation.details.MovieDetailsViewModel
import com.example.popcorn.presentation.home.HomeViewModel
import io.ktor.client.HttpClient

/**
 * Container de DI manual. A API Key é injetada por cada plataforma
 * (Android via BuildConfig, iOS via Info.plist alimentado por xcconfig).
 */
class DependencyContainer(apiKey: String) {

    private val httpClient: HttpClient = createHttpClient()

    private val remoteDataSource = MovieRemoteDataSource(
        httpClient = httpClient,
        apiKey = apiKey
    )

    val movieRepository: MovieRepository = MovieRepositoryImpl(remoteDataSource)

    val getHomeMoviesUseCase = GetHomeMoviesUseCase(movieRepository)
    val getMovieDetailsUseCase = GetMovieDetailsUseCase(movieRepository)

    fun makeHomeViewModel(): HomeViewModel = HomeViewModel(getHomeMoviesUseCase)
    fun makeMovieDetailsViewModel(): MovieDetailsViewModel =
        MovieDetailsViewModel(getMovieDetailsUseCase)
}
