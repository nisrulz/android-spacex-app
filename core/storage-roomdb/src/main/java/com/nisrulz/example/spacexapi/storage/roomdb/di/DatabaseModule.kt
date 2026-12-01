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
import com.nisrulz.example.spacexapi.storage.roomdb.SpaceXRoomDatabase
import com.nisrulz.example.spacexapi.storage.migrateDatabaseFileName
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
        fun provideDatabase(application: Application): SpaceXRoomDatabase {
            val databaseName = application.migrateDatabaseFileName(
                legacyName = SpaceXRoomDatabase.LEGACY_DATABASE_NAME,
                currentName = SpaceXRoomDatabase.DATABASE_NAME
            )
            return Room.databaseBuilder(
                application,
                klass = SpaceXRoomDatabase::class.java,
                name = databaseName
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .fallbackToDestructiveMigration()
                .build()
        }

        @Provides
        @Singleton
        fun provideLaunchInfoDao(database: SpaceXRoomDatabase) = database.launchInfoDao

        @Provides
        @Singleton
        fun provideRocketBookmarkDao(database: SpaceXRoomDatabase) = database.rocketBookmarkDao
    }
}
