package com.nisrulz.example.spacexapi.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class Images(
    val original: List<String>,
    val small: List<String>
)
