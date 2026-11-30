package com.nisrulz.example.spacexapi.domain.repository

import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import kotlinx.coroutines.flow.Flow

interface RocketsRepository {
    suspend fun getRockets(): List<RocketInfo>

    suspend fun getRocket(id: String): RocketInfo

    fun getBookmarkedRockets(): Flow<List<RocketInfo>>

    suspend fun setRocketBookmark(rocket: RocketInfo, bookmarked: Boolean)
}
