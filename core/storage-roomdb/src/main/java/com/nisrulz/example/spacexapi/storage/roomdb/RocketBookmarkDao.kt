package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nisrulz.example.spacexapi.storage.roomdb.entity.RocketBookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RocketBookmarkDao {
    @Query("SELECT * FROM RocketBookmarkEntity ORDER BY id")
    fun getAllBookmarkedRockets(): Flow<List<RocketBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RocketBookmarkEntity)

    @Query("DELETE FROM RocketBookmarkEntity WHERE id = :id")
    suspend fun delete(id: String)
}
