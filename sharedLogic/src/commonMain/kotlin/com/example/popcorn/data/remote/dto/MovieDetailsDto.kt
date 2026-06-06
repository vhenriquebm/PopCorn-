package com.example.popcorn.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailsDto(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String = "",
    @SerialName("original_title") val originalTitle: String = "",
    @SerialName("overview") val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("runtime") val runtime: Int? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("popularity") val popularity: Double = 0.0,
    @SerialName("original_language") val originalLanguage: String = "",
    @SerialName("status") val status: String = "",
    @SerialName("tagline") val tagline: String = "",
    @SerialName("genres") val genres: List<GenreDto> = emptyList(),
    @SerialName("spoken_languages") val spokenLanguages: List<SpokenLanguageDto> = emptyList()
)
