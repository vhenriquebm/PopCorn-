package com.example.popcorn.data.repository

import com.example.popcorn.data.mapper.toDomain
import com.example.popcorn.data.remote.MovieApi
import com.example.popcorn.domain.model.HomeMovies
import com.example.popcorn.domain.model.Movie
import com.example.popcorn.domain.model.MovieDetails
import com.example.popcorn.domain.repository.MovieRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class MovieRepositoryImpl(
    private val remoteDataSource: MovieApi
) : MovieRepository {

    override suspend fun getPopularMovies(): List<Movie> =
        remoteDataSource.getPopularMovies().results.map { it.toDomain() }

    override suspend fun getTopRatedMovies(): List<Movie> =
        remoteDataSource.getTopRatedMovies().results.map { it.toDomain() }

    override suspend fun getUpcomingMovies(): List<Movie> =
        remoteDataSource.getUpcomingMovies().results.map { it.toDomain() }

    override suspend fun getNowPlayingMovies(): List<Movie> =
        remoteDataSource.getNowPlayingMovies().results.map { it.toDomain() }

    override suspend fun getHomeMovies(): HomeMovies = coroutineScope {
        val popular = async { getPopularMovies() }
        val topRated = async { getTopRatedMovies() }
        val upcoming = async { getUpcomingMovies() }
        val nowPlaying = async { getNowPlayingMovies() }
        HomeMovies(
            popular = popular.await(),
            topRated = topRated.await(),
            upcoming = upcoming.await(),
            nowPlaying = nowPlaying.await()
        )
    }

    override suspend fun getMovieDetails(movieId: Int): MovieDetails =
        remoteDataSource.getMovieDetails(movieId).toDomain()
}
