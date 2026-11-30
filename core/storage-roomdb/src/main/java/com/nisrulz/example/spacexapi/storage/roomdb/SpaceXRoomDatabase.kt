package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchInfoEntity
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchesRemoteStateEntity
import com.nisrulz.example.spacexapi.storage.roomdb.entity.RocketBookmarkEntity

@Database(
    entities = [LaunchInfoEntity::class, LaunchesRemoteStateEntity::class, RocketBookmarkEntity::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(LaunchExtraDataTypeConverter::class)
abstract class SpaceXRoomDatabase : RoomDatabase() {
    abstract val launchInfoDao: LaunchInfoDao
    abstract val rocketBookmarkDao: RocketBookmarkDao

    companion object {
        const val DATABASE_NAME = "spacex_room.db"
        internal const val LEGACY_DATABASE_NAME = "spacex_launches_db"
    }
}
