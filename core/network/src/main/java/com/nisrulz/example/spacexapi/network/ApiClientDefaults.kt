package com.nisrulz.example.spacexapi.network

import kotlinx.serialization.json.Json

const val ApiTimeoutSeconds = 10L

val apiResponseJson = Json {
    coerceInputValues = true
    ignoreUnknownKeys = true
}
