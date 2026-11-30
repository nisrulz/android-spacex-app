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

                LoadType.APPEND -> {
                    val remoteState = localDataSource.getLaunchesRemoteState()
                    if (remoteState?.endReached == true) {
                        MediatorResult.Success(endOfPaginationReached = true)
                    } else {
                        loadPage(
                            offset = remoteState?.nextOffset ?: localDataSource.getLaunchCount(),
                            limit = state.config.pageSize,
                            replaceExisting = false,
                        )
                    }
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            MediatorResult.Error(error)
        }
    }

    private suspend fun loadPage(
        offset: Int,
        limit: Int,
        replaceExisting: Boolean,
    ): MediatorResult {
        val response = remoteDataSource.getLaunchesPage(
            LaunchesQueryRequest(
                options = LaunchesQueryOptions(
                    limit = limit,
                    offset = offset,
                    page = offset / limit + 1,
                ),
            ),
        )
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
