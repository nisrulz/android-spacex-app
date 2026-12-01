package com.nisrulz.example.spacexapi.network.retrofit.di

import android.util.Log
import com.nisrulz.example.spacexapi.network.retrofit.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

internal class CacheLoggingInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        if (!BuildConfig.DEBUG) return response

        val source = when {
            response.cacheResponse != null -> "CACHE"
            response.networkResponse != null -> "NETWORK"
            else -> null
        }
        source?.let {
            Log.d(LOG_TAG, "Successful Response from $it: ${request.method} ${request.url}")
        }
        return response
    }

    private companion object {
        const val LOG_TAG = "OkHttp"
    }
}
