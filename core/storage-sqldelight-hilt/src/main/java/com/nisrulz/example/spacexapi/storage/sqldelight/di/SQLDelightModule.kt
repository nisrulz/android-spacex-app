package com.nisrulz.example.spacexapi.storage.sqldelight.di

import android.app.Application
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.nisrulz.example.spacexapi.storage.LocalDataSource
import com.nisrulz.example.spacexapi.storage.LaunchesLocalDataSource
import com.nisrulz.example.spacexapi.storage.RocketsLocalDataSource
import com.nisrulz.example.spacexapi.storage.migrateDatabaseFileName
import com.nisrulz.example.spacexapi.storage.sqldelight.SQLDelightLocalDataSource
import com.nisrulz.example.spacexapi.storage.sqldelight.SpaceXDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SQLDelightModule {

    @Provides
    @Singleton
    fun provideLocalDataSource(database: SpaceXDatabase): LocalDataSource {
        return SQLDelightLocalDataSource(database)
    }

    @Provides
    @Singleton
    fun provideLaunchesLocalDataSource(localDataSource: LocalDataSource): LaunchesLocalDataSource =
        localDataSource

    @Provides
    @Singleton
    fun provideRocketsLocalDataSource(localDataSource: LocalDataSource): RocketsLocalDataSource =
        localDataSource

    @Provides
    @Singleton
    fun provideDatabase(application: Application): SpaceXDatabase {
        val databaseName = application.migrateDatabaseFileName(
            legacyName = "spacex_launches.db",
            currentName = "spacex_sqldelight.db"
        )
        val driver = AndroidSqliteDriver(
            schema = SpaceXDatabase.Schema,
            context = application,
            name = databaseName
        )
        return SpaceXDatabase(driver)
    }
}
