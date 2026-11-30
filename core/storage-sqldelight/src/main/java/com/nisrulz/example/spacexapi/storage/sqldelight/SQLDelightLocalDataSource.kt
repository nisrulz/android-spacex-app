package com.nisrulz.example.spacexapi.storage.sqldelight

import androidx.paging.PagingSource
import androidx.paging.map
import app.cash.sqldelight.paging3.QueryPagingSource
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.storage.LaunchesRemoteState
import com.nisrulz.example.spacexapi.storage.LocalDataSource
import com.nisrulz.example.spacexapi.storage.sqldelight.LaunchInfoEntity
import com.nisrulz.example.spacexapi.storage.sqldelight.mapper.toDomainModel
import com.nisrulz.example.spacexapi.storage.sqldelight.mapper.toDomainModelList
import com.nisrulz.example.spacexapi.storage.sqldelight.mapper.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SQLDelightLocalDataSource(
    private val database: SpaceXDatabase
) : LocalDataSource {

    private val queries = database.launchInfoQueries
    private val rocketBookmarkQueries = database.rocketBookmarkQueries
    private val json = Json { ignoreUnknownKeys = true }

    override fun getAll(): Flow<List<LaunchInfo>> {
        return queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { it.toDomainModelList() }
    }

    override fun getPagedLaunches(): PagingSource<Int, LaunchInfo> {
        return QueryPagingSource(
            countQuery = queries.selectLaunchCount(),
            transacter = database,
            context = Dispatchers.IO,
            queryProvider = { limit, offset ->
                queries.selectPaged(
                    limit,
                    offset,
                    mapper = {
                        id,
                        date_local,
                        details,
                        extraDataJson,
                        flight_number,
                        logo,
                        name,
                        success,
                        isBookmarked,
                        position,
                        isInLaunchFeed,
                        ->
                    LaunchInfoEntity(
                        id = id,
                        date_local = date_local,
                        details = details,
                        extraDataJson = extraDataJson,
                        flight_number = flight_number,
                        logo = logo,
                        name = name,
                        success = success,
                        isBookmarked = isBookmarked,
                        position = position,
                        isInLaunchFeed = isInLaunchFeed,
                    ).toDomainModel()
                    },
                )
            },
        )
    }

    override suspend fun getLaunchCount(): Int = queries.selectLaunchCount().executeAsOne().toInt()

    override suspend fun getLaunchesRemoteState(): LaunchesRemoteState? {
        return queries.selectRemoteState().executeAsOneOrNull()?.let { state ->
            LaunchesRemoteState(
                nextOffset = state.nextOffset.toInt(),
                endReached = state.endReached == 1L,
            )
        }
    }

    override suspend fun saveLaunchPage(
        items: List<LaunchInfo>,
        offset: Int,
        state: LaunchesRemoteState,
        replaceExisting: Boolean,
    ) {
        database.transaction {
            val bookmarkedIds = queries.selectBookmarkedIds().executeAsList().toSet()
            if (replaceExisting) {
                queries.deactivateLaunchFeed()
                queries.deleteUnbookmarked()
            }
            items.forEachIndexed { index, launch ->
                val entity = launch.toEntity(position = (offset + index).toLong()).copy(
                    isBookmarked = if (launch.isBookmarked || launch.id in bookmarkedIds) 1L else 0L,
                )
                insert(entity)
            }
            queries.saveRemoteState(
                nextOffset = state.nextOffset.toLong(),
                endReached = if (state.endReached) 1L else 0L,
            )
        }
    }

    override fun getAllBookmarked(): Flow<List<LaunchInfo>> {
        return queries.selectBookmarked()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { it.toDomainModelList() }
    }

    override fun getAllBookmarkedRockets(): Flow<List<RocketInfo>> =
        rocketBookmarkQueries.selectAllBookmarkedRockets()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { records ->
                records.map { record ->
                    json.decodeFromString(RocketInfo.serializer(), record.rocketJson)
                }
            }

    override suspend fun setRocketBookmarked(rocket: RocketInfo, bookmarked: Boolean) {
        if (bookmarked) {
            rocketBookmarkQueries.upsertRocketBookmark(
                id = rocket.id,
                rocketJson = json.encodeToString(RocketInfo.serializer(), rocket.copy(isBookmarked = true))
            )
        } else {
            rocketBookmarkQueries.deleteRocketBookmark(rocket.id)
        }
    }

    override fun observeById(id: String): Flow<LaunchInfo?> {
        return queries.selectById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomainModel() }
    }

    override suspend fun getById(id: String): LaunchInfo? {
        return queries.selectById(id).executeAsOneOrNull()?.toDomainModel()
    }

    override suspend fun insert(launchInfo: LaunchInfo) {
        database.transaction { insertPreservingFeedMetadata(launchInfo) }
    }

    override suspend fun insertAll(launchInfoList: List<LaunchInfo>) {
        database.transaction { launchInfoList.forEach { insertPreservingFeedMetadata(it) } }
    }

    override suspend fun replaceAllPreservingBookmarks(launchInfoList: List<LaunchInfo>) {
        saveLaunchPage(
            items = launchInfoList,
            offset = 0,
            state = LaunchesRemoteState(nextOffset = launchInfoList.size, endReached = true),
            replaceExisting = true,
        )
    }

    override suspend fun update(launchInfo: LaunchInfo) {
        val entity = launchInfo.toEntity()
        queries.updateLaunch(
            date_local = entity.date_local,
            details = entity.details,
            extraDataJson = entity.extraDataJson,
            flight_number = entity.flight_number,
            logo = entity.logo,
            name = entity.name,
            success = entity.success,
            isBookmarked = entity.isBookmarked,
            id = entity.id,
        )
    }

    override suspend fun delete(launchInfo: LaunchInfo) {
        queries.deleteLaunch(launchInfo.id)
    }

    override suspend fun deleteAll() {
        database.transaction {
            queries.deleteAll()
            queries.deleteRemoteState()
        }
    }

    private fun insertPreservingFeedMetadata(launchInfo: LaunchInfo) {
        val previous = queries.selectById(launchInfo.id).executeAsOneOrNull()
        val entity = launchInfo.toEntity(
            position = previous?.position ?: queries.selectNextPosition().executeAsOne(),
            isInLaunchFeed = previous?.isInLaunchFeed ?: 1L,
        ).copy(
            isBookmarked = if (launchInfo.isBookmarked || previous?.isBookmarked == 1L) 1L else 0L,
        )
        insert(entity)
    }

    private fun insert(entity: LaunchInfoEntity) {
        queries.insertOrReplace(
            id = entity.id,
            date_local = entity.date_local,
            details = entity.details,
            extraDataJson = entity.extraDataJson,
            flight_number = entity.flight_number,
            logo = entity.logo,
            name = entity.name,
            success = entity.success,
            isBookmarked = entity.isBookmarked,
            position = entity.position,
            isInLaunchFeed = entity.isInLaunchFeed,
        )
    }
}
