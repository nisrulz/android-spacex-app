package com.nisrulz.example.spacexapi.storage.roomdb.di

import android.app.Application
import androidx.room.Room
import com.nisrulz.example.spacexapi.storage.LocalDataSource
import com.nisrulz.example.spacexapi.storage.LaunchesLocalDataSource
import com.nisrulz.example.spacexapi.storage.RocketsLocalDataSource
import com.nisrulz.example.spacexapi.storage.roomdb.MIGRATION_1_2
import com.nisrulz.example.spacexapi.storage.roomdb.MIGRATION_2_3
import com.nisrulz.example.spacexapi.storage.roomdb.MIGRATION_3_4
import com.nisrulz.example.spacexapi.storage.roomdb.RoomLocalDataSource
import com.nisrulz.example.spacexapi.storage.roomdb.SpaceXLaunchesDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    @Binds
    @Singleton
    abstract fun bindLocalDataSource(impl: RoomLocalDataSource): LocalDataSource

    @Binds
    @Singleton
    abstract fun bindLaunchesLocalDataSource(impl: RoomLocalDataSource): LaunchesLocalDataSource

    @Binds
    @Singleton
    abstract fun bindRocketsLocalDataSource(impl: RoomLocalDataSource): RocketsLocalDataSource

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(application: Application): SpaceXLaunchesDatabase {
            return Room.databaseBuilder(
                application,
                klass = SpaceXLaunchesDatabase::class.java,
                name = SpaceXLaunchesDatabase.DATABASE_NAME
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .fallbackToDestructiveMigration()
                .build()
        }

        @Provides
        @Singleton
        fun provideLaunchInfoDao(database: SpaceXLaunchesDatabase) = database.dao

        @Provides
        @Singleton
        fun provideRocketBookmarkDao(database: SpaceXLaunchesDatabase) = database.rocketBookmarkDao
    }
}
