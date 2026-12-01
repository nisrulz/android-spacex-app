package com.nisrulz.example.spacexapi.domain.usecase

import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.domain.repository.LaunchesRepository
import javax.inject.Inject

class ToggleLaunchBookmark
    @Inject
    constructor(
        private val repository: LaunchesRepository,
    ) {
        suspend operator fun invoke(launchInfo: LaunchInfo) = repository.setLaunchBookmark(launchInfo.id, !launchInfo.isBookmarked)
    }
