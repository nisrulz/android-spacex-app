package com.nisrulz.example.spacexapi.storage

data class LaunchesRemoteState(
    val nextOffset: Int,
    val endReached: Boolean,
)
