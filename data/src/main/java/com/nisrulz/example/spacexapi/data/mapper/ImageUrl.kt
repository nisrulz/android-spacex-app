package com.nisrulz.example.spacexapi.data.mapper

import com.nisrulz.example.spacexapi.data.BuildConfig
import java.net.URI

internal fun String.resolveImageUrl(): String =
    if (startsWith('/')) URI(BuildConfig.API_BASE_URL).resolve(this).toString() else this
