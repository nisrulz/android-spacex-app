package com.nisrulz.example.spacexapi.network

import com.nisrulz.example.spacexapi.network.dto.LaunchInfoResponse
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryRequest
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryResponse

interface LaunchesRemoteDataSource {
    suspend fun getAllLaunches(): List<LaunchInfoResponse>

    suspend fun getLaunchesPage(request: LaunchesQueryRequest): LaunchesQueryResponse
}
