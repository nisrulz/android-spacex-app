package com.nisrulz.example.spacexapi.storage.roomdb

import androidx.paging.PagingSource
import androidx.paging.map
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.storage.LaunchesRemoteState
import com.nisrulz.example.spacexapi.storage.LocalDataSource
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchesRemoteStateEntity
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toDomainModel
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toDomainModelList
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toEntity
import com.nisrulz.example.spacexapi.storage.roomdb.mapper.toEntityList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomLocalDataSource @Inject constructor(
    private val dao: LaunchInfoDao
) : LocalDataSource {

    override fun getAll(): Flow<List<LaunchInfo>> {
        return dao.getAll().map { entities ->
            entities.toDomainModelList()
        }
    }

    override fun getPagedLaunches(): PagingSource<Int, LaunchInfo> {
        return dao.getPagedLaunches().map { it.toDomainModel() }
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

    override fun getAllBookmarked(): Flow<List<LaunchInfo>> {
        return dao.getAllBookmarked().map { entities ->
            entities.toDomainModelList()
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
