package com.nisrulz.example.spacexapi.storage.roomdb.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RocketBookmarkEntity(
    @PrimaryKey val id: String,
    val rocketJson: String
)
