package com.nisrulz.example.spacexapi.utils

import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.util.DebugLogger
import com.nisrulz.example.spacexapi.BuildConfig
import okio.Path.Companion.toOkioPath

interface CoilCache : SingletonImageLoader.Factory

class DefaultCoilCache(
    private val debugBuild: Boolean = BuildConfig.DEBUG,
) : CoilCache {
    override fun newImageLoader(context: Context): ImageLoader {
        val builder = ImageLoader.Builder(context)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.1)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCache {
                DiskCache.Builder()
                    .maxSizePercent(0.03)
                    .directory(context.cacheDir.resolve("image_cache").toOkioPath())
                    .build()
            }

        if (debugBuild) {
            builder.logger(DebugLogger())
        }

        return builder.build()
    }
}
