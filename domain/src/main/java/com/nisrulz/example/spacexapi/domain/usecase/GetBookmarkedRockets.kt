package com.nisrulz.example.spacexapi.domain.usecase

import com.nisrulz.example.spacexapi.domain.repository.RocketsRepository

class GetBookmarkedRockets(
    private val repository: RocketsRepository
) {
    operator fun invoke() = repository.getBookmarkedRockets()
}
