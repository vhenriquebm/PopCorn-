package com.example.popcorn.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.popcorn.domain.model.MovieDetails
import com.example.popcorn.domain.usecase.GetMovieDetailsUseCase
import com.example.popcorn.presentation.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieDetailsViewModel(
    private val getMovieDetailsUseCase: GetMovieDetailsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<MovieDetails>>(UiState.Loading)
    val state: StateFlow<UiState<MovieDetails>> = _state.asStateFlow()

    fun load(movieId: Int) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val details = getMovieDetailsUseCase(movieId)
                _state.value = UiState.Success(details)
            } catch (t: Throwable) {
                _state.value = UiState.Error(t.message ?: "Erro inesperado")
            }
        }
    }
}
