package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.paging.PagingSource
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.storage.LaunchesRemoteState
import com.nisrulz.example.spacexapi.storage.LocalDataSource
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchesRemoteStateEntity
import com.nisrulz.example.spacexapi.storage.roomdb.entity.RocketBookmarkEntity
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toDomainModel
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toDomainModelList
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toEntity
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toEntityList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class RoomLocalDataSource @Inject constructor(
    private val dao: LaunchInfoDao,
    private val rocketBookmarkDao: RocketBookmarkDao
) : LocalDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    override fun getAll(): Flow<List<LaunchInfo>> {
        return dao.getAll().map { entities ->
            entities.toDomainModelList()
        }
    }

    override fun getPagedLaunches(): PagingSource<Int, LaunchInfo> {
        return dao.getPagedLaunches()
    }

    override suspend fun getLaunchCount(): Int = dao.getLaunchCount()

    override suspend fun getLaunchesRemoteState(): LaunchesRemoteState? {
        return dao.getRemoteState(LaunchesRemoteStateEntity.LAUNCHES_KEY)?.let {
            LaunchesRemoteState(nextOffset = it.nextOffset, endReached = it.endReached)
        }
    }

    override suspend fun saveLaunchPage(
        items: List<LaunchInfo>,
        offset: Int,
        state: LaunchesRemoteState,
        replaceExisting: Boolean,
    ) {
        val entities = items.mapIndexed { index, launch -> launch.toEntity(position = offset + index) }
        dao.saveLaunchPage(
            items = entities,
            state = LaunchesRemoteStateEntity(
                nextOffset = state.nextOffset,
                endReached = state.endReached,
            ),
            replaceExisting = replaceExisting,
        )
    }

    override fun getBookmarkedLaunches(): Flow<List<LaunchInfo>> {
        return dao.getBookmarkedLaunches().map { entities ->
            entities.toDomainModelList()
        }
    }

    override fun getAllBookmarkedRockets(): Flow<List<RocketInfo>> =
        rocketBookmarkDao.getAllBookmarkedRockets().map { entities ->
            entities.map { entity ->
                json.decodeFromString(RocketInfo.serializer(), entity.rocketJson)
            }
        }

    override suspend fun setRocketBookmarked(rocket: RocketInfo, bookmarked: Boolean) {
        if (bookmarked) {
            rocketBookmarkDao.upsert(
                RocketBookmarkEntity(
                    id = rocket.id,
                    rocketJson = json.encodeToString(RocketInfo.serializer(), rocket.copy(isBookmarked = true))
                )
            )
        } else {
            rocketBookmarkDao.delete(rocket.id)
        }
    }

    override fun observeById(id: String): Flow<LaunchInfo?> {
        return dao.observeById(id).map { entity ->
            entity?.toDomainModel()
        }
    }

    override suspend fun getById(id: String): LaunchInfo? {
        return dao.getById(id)?.toDomainModel()
    }

    override suspend fun insert(launchInfo: LaunchInfo) {
        dao.insertPreservingFeedMetadata(launchInfo.toEntity())
    }

    override suspend fun insertAll(launchInfoList: List<LaunchInfo>) {
        dao.insertAllPreservingFeedMetadata(launchInfoList.toEntityList())
    }

    override suspend fun replaceAllPreservingBookmarks(launchInfoList: List<LaunchInfo>) {
        val entities = launchInfoList.mapIndexed { index, launch -> launch.toEntity(index) }
        dao.saveLaunchPage(
            items = entities,
            state = LaunchesRemoteStateEntity(nextOffset = entities.size, endReached = true),
            replaceExisting = true,
        )
    }

    override suspend fun update(launchInfo: LaunchInfo) {
        dao.updatePreservingFeedMetadata(launchInfo.toEntity())
    }

    override suspend fun delete(launchInfo: LaunchInfo) {
        dao.delete(launchInfo.toEntity())
    }

    override suspend fun deleteAll() {
        dao.deleteAll()
    }
}
