package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchInfoEntity
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchesRemoteStateEntity

@Database(
    entities = [LaunchInfoEntity::class, LaunchesRemoteStateEntity::class],
    version = 3,
    exportSchema = false
)
@TypeConverters(LaunchExtraDataTypeConverter::class)
abstract class SpaceXLaunchesDatabase : RoomDatabase() {
    abstract val dao: LaunchInfoDao

    companion object {
        const val DATABASE_NAME = "spacex_launches_db"
    }
}
