package com.nisrulz.example.spacexapi.domain.usecase

import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.repository.RocketsRepository

class SetRocketBookmark(
    private val repository: RocketsRepository
) {
    suspend operator fun invoke(rocket: RocketInfo, bookmarked: Boolean) =
        repository.setRocketBookmark(rocket, bookmarked)
}
