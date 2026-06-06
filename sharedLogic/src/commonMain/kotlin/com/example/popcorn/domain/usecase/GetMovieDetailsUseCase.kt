package com.example.popcorn.domain.usecase

import com.example.popcorn.domain.model.MovieDetails
import com.example.popcorn.domain.repository.MovieRepository

class GetMovieDetailsUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int): MovieDetails =
        repository.getMovieDetails(movieId)
}
