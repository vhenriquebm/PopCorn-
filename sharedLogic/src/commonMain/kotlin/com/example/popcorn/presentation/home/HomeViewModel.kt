package com.example.popcorn.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.popcorn.domain.model.HomeMovies
import com.example.popcorn.domain.usecase.GetHomeMoviesUseCase
import com.example.popcorn.presentation.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getHomeMoviesUseCase: GetHomeMoviesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<HomeMovies>>(UiState.Loading)
    val state: StateFlow<UiState<HomeMovies>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                val movies = getHomeMoviesUseCase()
                _state.value = UiState.Success(movies)
            } catch (t: Throwable) {
                _state.value = UiState.Error(t.message ?: "Erro inesperado")
            }
        }
    }
}
