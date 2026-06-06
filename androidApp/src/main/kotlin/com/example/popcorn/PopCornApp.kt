package com.example.popcorn

import android.app.Application
import com.example.popcorn.di.DependencyContainer

class PopCornApp : Application() {
    lateinit var container: DependencyContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DependencyContainer(apiKey = BuildConfig.TMDB_API_KEY)
    }
}
