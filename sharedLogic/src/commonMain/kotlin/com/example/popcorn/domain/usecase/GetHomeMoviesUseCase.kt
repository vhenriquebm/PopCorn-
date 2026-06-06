package com.example.popcorn.domain.usecase

import com.example.popcorn.domain.model.HomeMovies
import com.example.popcorn.domain.repository.MovieRepository

class GetHomeMoviesUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(): HomeMovies = repository.getHomeMovies()
}
