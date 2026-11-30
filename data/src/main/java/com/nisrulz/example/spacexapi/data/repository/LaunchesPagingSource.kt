package com.nisrulz.example.spacexapi.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.nisrulz.example.spacexapi.data.mapper.toDomainModelList
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.network.RemoteDataSource
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryOptions
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryRequest
import com.nisrulz.example.spacexapi.storage.LocalDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class LaunchesPagingSource(
    private val remoteDataSource: RemoteDataSource,
    private val localDataSource: LocalDataSource
) : PagingSource<Int, LaunchInfo>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, LaunchInfo> {
        val offset = params.key ?: 0

        return try {
            val response = remoteDataSource.getLaunchesPage(
                LaunchesQueryRequest(
                    options = LaunchesQueryOptions(
                        limit = params.loadSize,
                        offset = offset,
                        page = offset / params.loadSize + 1
                    )
                )
            )
            val bookmarkedIds = localDataSource.getAllBookmarked()
                .first()
                .map { it.id }
                .toSet()
            val launches = response.docs.toDomainModelList().map { launch ->
                launch.copy(isBookmarked = launch.id in bookmarkedIds)
            }
            localDataSource.insertAll(launches)

            LoadResult.Page(
                data = launches,
                prevKey = null,
                nextKey = if (response.hasNextPage && launches.isNotEmpty()) {
                    offset + launches.size
                } else {
                    null
                }
            )
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val cachedLaunches = try {
                localDataSource.getAll().first()
            } catch (storageError: Exception) {
                return LoadResult.Error(storageError)
            }

            if (cachedLaunches.isEmpty()) {
                LoadResult.Error(error)
            } else {
                val launches = cachedLaunches.drop(offset).take(params.loadSize)
                LoadResult.Page(
                    data = launches,
                    prevKey = null,
                    nextKey = if (offset + launches.size < cachedLaunches.size) {
                        offset + launches.size
                    } else {
                        null
                    }
                )
            }
        }
    }

    override fun getRefreshKey(state: PagingState<Int, LaunchInfo>): Int? =
        state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.let { page ->
                page.nextKey?.minus(page.data.size)
            }
        }
}
