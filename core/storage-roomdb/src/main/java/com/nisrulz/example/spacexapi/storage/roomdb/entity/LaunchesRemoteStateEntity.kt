package com.nisrulz.example.spacexapi.storage.roomdb.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class LaunchesRemoteStateEntity(
    @PrimaryKey val id: String = LAUNCHES_KEY,
    val nextOffset: Int,
    val endReached: Boolean,
) {
    companion object {
        const val LAUNCHES_KEY = "launches"
    }
}
