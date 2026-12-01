package com.nisrulz.example.spacexapi.domain.usecase

import com.nisrulz.example.spacexapi.domain.repository.RocketsRepository

class GetRockets(
    private val repository: RocketsRepository
) {
    suspend operator fun invoke() = repository.getRockets()
}
