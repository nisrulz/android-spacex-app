package com.nisrulz.example.spacexapi.network

import com.nisrulz.example.spacexapi.network.dto.RocketResponse

interface RocketsRemoteDataSource {
    suspend fun getAllRockets(): List<RocketResponse>

    suspend fun getRocket(id: String): RocketResponse
}
