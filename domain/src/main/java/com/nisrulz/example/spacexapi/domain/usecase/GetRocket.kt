package com.nisrulz.example.spacexapi.domain.usecase

import com.nisrulz.example.spacexapi.domain.repository.RocketsRepository

class GetRocket(
    private val repository: RocketsRepository
) {
    suspend operator fun invoke(id: String) = repository.getRocket(id)
}
