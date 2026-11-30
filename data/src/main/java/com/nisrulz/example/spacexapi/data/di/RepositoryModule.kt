package com.nisrulz.example.spacexapi.data.di

import android.content.Context
import com.nisrulz.example.spacexapi.common.contract.utils.NetworkUtils
import com.nisrulz.example.spacexapi.data.repository.LaunchesRepositoryImpl
import com.nisrulz.example.spacexapi.data.repository.RocketsRepositoryImpl
import com.nisrulz.example.spacexapi.domain.repository.LaunchesRepository
import com.nisrulz.example.spacexapi.domain.repository.RocketsRepository
import com.nisrulz.example.spacexapi.network.LaunchesRemoteDataSource
import com.nisrulz.example.spacexapi.network.RocketsRemoteDataSource
import com.nisrulz.example.spacexapi.storage.LaunchesLocalDataSource
import com.nisrulz.example.spacexapi.storage.RocketsLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
class RepositoryModule {
    @Provides
    @ViewModelScoped
    fun provideRocketsRepository(
        remoteDataSource: RocketsRemoteDataSource,
        localDataSource: RocketsLocalDataSource
    ): RocketsRepository = RocketsRepositoryImpl(remoteDataSource, localDataSource)

    @Provides
    @ViewModelScoped
    fun provideRepository(
        localDataSource: LaunchesLocalDataSource,
        remoteDataSource: LaunchesRemoteDataSource,
        networkUtils: NetworkUtils
    ): LaunchesRepository {
        return LaunchesRepositoryImpl(
            localDataSource = localDataSource,
            remoteDataSource = remoteDataSource,
            networkUtils = networkUtils
        )
    }

    @Provides
    @ViewModelScoped
    fun provideNetworkUtils(
        @ApplicationContext context: Context
    ) = NetworkUtils(context.applicationContext)
}
