package com.nisrulz.example.spacexapi.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class LaunchesQueryResponse(
    val docs: List<LaunchInfoResponse> = emptyList(),
    val hasNextPage: Boolean = false
)
