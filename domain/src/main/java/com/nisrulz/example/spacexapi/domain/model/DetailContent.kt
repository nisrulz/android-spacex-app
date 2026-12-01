package com.nisrulz.example.spacexapi.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DetailField(
    val label: String,
    val value: String,
)

@Serializable
data class DetailLink(
    val label: String,
    val url: String,
)
