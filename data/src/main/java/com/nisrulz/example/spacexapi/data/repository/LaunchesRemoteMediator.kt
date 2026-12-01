package com.nisrulz.example.spacexapi.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.nisrulz.example.spacexapi.data.mapper.toDomainModelList
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.network.LaunchesRemoteDataSource
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryOptions
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryRequest
import com.nisrulz.example.spacexapi.storage.LaunchesRemoteState
import com.nisrulz.example.spacexapi.storage.LaunchesLocalDataSource
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalPagingApi::class)
class LaunchesRemoteMediator(
    private val remoteDataSource: LaunchesRemoteDataSource,
    private val localDataSource: LaunchesLocalDataSource,
) : RemoteMediator<Int, LaunchInfo>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, LaunchInfo>,
    ): MediatorResult {
        return try {
            when (loadType) {
                LoadType.REFRESH -> loadPage(
                    offset = 0,
                    limit = state.config.initialLoadSize,
                    replaceExisting = true,
                )

                LoadType.PREPEND -> MediatorResult.Success(endOfPaginationReached = true)

                LoadType.APPEND -> appendPage(state.config.pageSize)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            MediatorResult.Error(error)
        }
    }

    private suspend fun appendPage(pageSize: Int): MediatorResult {
        val remoteState = localDataSource.getLaunchesRemoteState()
        if (remoteState?.endReached == true) {
            return MediatorResult.Success(endOfPaginationReached = true)
        }

        val nextOffset = remoteState?.nextOffset ?: localDataSource.getLaunchCount()
        return loadPage(offset = nextOffset, limit = pageSize, replaceExisting = false)
    }

    private suspend fun loadPage(
        offset: Int,
        limit: Int,
        replaceExisting: Boolean,
    ): MediatorResult {
        val options = LaunchesQueryOptions(
            limit = limit,
            offset = offset,
            page = offset / limit + 1,
        )
        val response = remoteDataSource.getLaunchesPage(LaunchesQueryRequest(options = options))
        val launches = response.docs.toDomainModelList()
        val endReached = launches.isEmpty() || !response.hasNextPage
        localDataSource.saveLaunchPage(
            items = launches,
            offset = offset,
            state = LaunchesRemoteState(
                nextOffset = offset + launches.size,
                endReached = endReached,
            ),
            replaceExisting = replaceExisting,
        )
        return MediatorResult.Success(endOfPaginationReached = endReached)
    }
}
