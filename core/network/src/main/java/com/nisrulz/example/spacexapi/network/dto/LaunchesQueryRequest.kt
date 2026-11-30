package com.nisrulz.example.spacexapi.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LaunchesQueryRequest(
    val query: Map<String, String> = emptyMap(),
    val options: LaunchesQueryOptions
)

@Serializable
data class LaunchesQueryOptions(
    val limit: Int,
    val offset: Int,
    val page: Int
)
