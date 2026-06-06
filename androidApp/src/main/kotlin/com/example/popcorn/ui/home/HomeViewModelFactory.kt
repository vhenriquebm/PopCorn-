package com.example.popcorn.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.popcorn.di.DependencyContainer

class HomeViewModelFactory(
    private val container: DependencyContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return container.makeHomeViewModel() as T
    }
}
