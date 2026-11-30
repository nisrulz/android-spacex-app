package com.nisrulz.example.spacexapi.storage.roomdb.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(indices = [Index(value = ["position"])])
data class LaunchInfoEntity(
    val date_local: String,
    val details: String?,
    val extraDataJson: String? = null,
    val flight_number: Int,
    @PrimaryKey val id: String,
    val logo: String?,
    val name: String,
    val success: Boolean,
    val isBookmarked: Boolean = false,
    @ColumnInfo(defaultValue = "0") val position: Int = 0,
    @ColumnInfo(defaultValue = "1") val isInLaunchFeed: Boolean = true,
)
