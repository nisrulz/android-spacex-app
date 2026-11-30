package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchInfoEntity
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchesRemoteStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LaunchInfoDao {
    @Query("SELECT * from LaunchInfoEntity WHERE isInLaunchFeed = 1 ORDER BY position, id")
    fun getAll(): Flow<List<LaunchInfoEntity>>

    @Query("SELECT date_local, details, extraDataJson AS extraData, flight_number, id, logo, name, success, isBookmarked FROM LaunchInfoEntity WHERE isInLaunchFeed = 1 ORDER BY position, id")
    fun getPagedLaunches(): PagingSource<Int, LaunchInfo>

    @Query("SELECT COUNT(*) FROM LaunchInfoEntity WHERE isInLaunchFeed = 1")
    suspend fun getLaunchCount(): Int

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM LaunchInfoEntity WHERE isInLaunchFeed = 1")
    suspend fun getNextPosition(): Int

    @Query("SELECT * from LaunchInfoEntity where isBookmarked = 1")
    fun getBookmarkedLaunches(): Flow<List<LaunchInfoEntity>>

    @Query("SELECT * from LaunchInfoEntity where id = :id")
    fun observeById(id: String): Flow<LaunchInfoEntity?>

    @Query("SELECT * from LaunchInfoEntity where id = :id")
    suspend fun getById(id: String): LaunchInfoEntity?

    @Query("SELECT * from LaunchesRemoteStateEntity WHERE id = :id")
    suspend fun getRemoteState(id: String): LaunchesRemoteStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRemoteState(state: LaunchesRemoteStateEntity)

    @Query("DELETE FROM LaunchesRemoteStateEntity")
    suspend fun deleteRemoteState()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(listOfLaunchInfoEntities: List<LaunchInfoEntity>)

    @Transaction
    suspend fun saveLaunchPage(
        items: List<LaunchInfoEntity>,
        state: LaunchesRemoteStateEntity,
        replaceExisting: Boolean,
    ) {
        val bookmarkedIds = getBookmarkedIds().toSet()
        if (replaceExisting) {
            deactivateLaunchFeed()
            deleteUnbookmarked()
        }
        insertAll(items.map { item ->
            item.copy(isBookmarked = item.isBookmarked || item.id in bookmarkedIds)
        })
        saveRemoteState(state)
    }

    @Transaction
    suspend fun insertPreservingFeedMetadata(item: LaunchInfoEntity) {
        val existing = getById(item.id)
        val storedItem = item.copy(
            position = existing?.position ?: getNextPosition(),
            isInLaunchFeed = existing?.isInLaunchFeed ?: true,
            isBookmarked = item.isBookmarked || existing?.isBookmarked == true,
        )
        insert(storedItem)
    }

    @Transaction
    suspend fun insertAllPreservingFeedMetadata(items: List<LaunchInfoEntity>) {
        items.forEach { item ->
            val existing = getById(item.id)
            insert(
                item.copy(
                    position = existing?.position ?: getNextPosition(),
                    isInLaunchFeed = existing?.isInLaunchFeed ?: true,
                    isBookmarked = item.isBookmarked || existing?.isBookmarked == true,
                ),
            )
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(launchInfoEntity: LaunchInfoEntity)

    @Update
    suspend fun updateEntity(launchInfoEntity: LaunchInfoEntity)

    @Transaction
    suspend fun updatePreservingFeedMetadata(item: LaunchInfoEntity) {
        getById(item.id)?.let { existing ->
            updateEntity(item.copy(position = existing.position, isInLaunchFeed = existing.isInLaunchFeed))
        }
    }

    @Delete
    suspend fun delete(launchInfoEntity: LaunchInfoEntity)

    @Query("SELECT id from LaunchInfoEntity where isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Query("DELETE FROM LaunchInfoEntity")
    suspend fun deleteAllLaunches()

    @Transaction
    suspend fun deleteAll() {
        deleteAllLaunches()
        deleteRemoteState()
    }

    @Query("UPDATE LaunchInfoEntity SET isInLaunchFeed = 0")
    suspend fun deactivateLaunchFeed()

    @Query("DELETE FROM LaunchInfoEntity WHERE isBookmarked = 0")
    suspend fun deleteUnbookmarked()
}
