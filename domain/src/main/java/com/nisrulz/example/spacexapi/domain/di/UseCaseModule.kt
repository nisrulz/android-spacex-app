package com.nisrulz.example.spacexapi.domain.di

import com.nisrulz.example.spacexapi.domain.repository.LaunchesRepository
import com.nisrulz.example.spacexapi.domain.repository.RocketsRepository
import com.nisrulz.example.spacexapi.domain.usecase.GetBookmarkedLaunches
import com.nisrulz.example.spacexapi.domain.usecase.GetLaunches
import com.nisrulz.example.spacexapi.domain.usecase.GetBookmarkedRockets
import com.nisrulz.example.spacexapi.domain.usecase.GetLaunchDetail
import com.nisrulz.example.spacexapi.domain.usecase.GetRockets
import com.nisrulz.example.spacexapi.domain.usecase.GetRocket
import com.nisrulz.example.spacexapi.domain.usecase.SetRocketBookmark
import com.nisrulz.example.spacexapi.domain.usecase.ToggleLaunchBookmark
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
class UseCaseModule {
    @Provides
    @ViewModelScoped
    fun provideGetRocketsUseCase(repository: RocketsRepository): GetRockets = GetRockets(repository)

    @Provides
    @ViewModelScoped
    fun provideGetRocketUseCase(repository: RocketsRepository): GetRocket = GetRocket(repository)

    @Provides
    @ViewModelScoped
    fun provideGetBookmarkedRocketsUseCase(
        repository: RocketsRepository
    ): GetBookmarkedRockets = GetBookmarkedRockets(repository)

    @Provides
    @ViewModelScoped
    fun provideSetRocketBookmarkUseCase(
        repository: RocketsRepository
    ): SetRocketBookmark = SetRocketBookmark(repository)

    @Provides
    @ViewModelScoped
    fun provideGetAllLaunchesUseCase(repository: LaunchesRepository): GetLaunches {
        return GetLaunches(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideGetAllBookmarkedLaunchesUseCase(
        repository: LaunchesRepository
    ): GetBookmarkedLaunches {
        return GetBookmarkedLaunches(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideGetLaunchDetailUseCase(repository: LaunchesRepository): GetLaunchDetail {
        return GetLaunchDetail(repository)
    }

    @Provides
    @ViewModelScoped
    fun provideToggleLaunchBookmarkUseCase(repository: LaunchesRepository): ToggleLaunchBookmark {
        return ToggleLaunchBookmark(repository)
    }
}
