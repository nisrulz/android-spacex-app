package com.nisrulz.example.spacexapi.network.ktor

import com.nisrulz.example.spacexapi.network.RemoteDataSource
import com.nisrulz.example.spacexapi.network.dto.LaunchInfoResponse
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryRequest
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import javax.inject.Inject

class KtorApi @Inject constructor(
    private val httpClient: HttpClient
) : RemoteDataSource {

    override suspend fun getAllLaunches(): List<LaunchInfoResponse> {
        return httpClient.get("v5/launches").body()
    }

    override suspend fun getLaunchesPage(request: LaunchesQueryRequest): LaunchesQueryResponse {
        return httpClient.post("v5/launches/query") {
            setBody(request)
        }.body()
    }
}
