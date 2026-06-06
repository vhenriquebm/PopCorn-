package com.example.popcorn

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform