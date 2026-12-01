package com.nisrulz.example.spacexapi.storage

import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import kotlinx.coroutines.flow.Flow

interface RocketsLocalDataSource {
    fun getAllBookmarkedRockets(): Flow<List<RocketInfo>>

    suspend fun setRocketBookmarked(rocket: RocketInfo, bookmarked: Boolean)
}
