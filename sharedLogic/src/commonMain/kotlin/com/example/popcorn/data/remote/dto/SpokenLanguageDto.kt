package com.example.popcorn.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SpokenLanguageDto(
    @SerialName("iso_639_1") val iso6391: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("english_name") val englishName: String = ""
)
