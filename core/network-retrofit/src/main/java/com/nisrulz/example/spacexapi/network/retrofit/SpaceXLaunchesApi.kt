package com.nisrulz.example.spacexapi.network.retrofit

import com.nisrulz.example.spacexapi.network.RemoteDataSource
import com.nisrulz.example.spacexapi.network.dto.LaunchInfoResponse
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryRequest
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SpaceXLaunchesApi : RemoteDataSource {
    @GET("v5/launches")
    override suspend fun getAllLaunches(): List<LaunchInfoResponse>

    @POST("v5/launches/query")
    override suspend fun getLaunchesPage(@Body request: LaunchesQueryRequest): LaunchesQueryResponse
}
