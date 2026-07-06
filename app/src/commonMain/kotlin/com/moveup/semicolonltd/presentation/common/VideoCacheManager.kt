package com.moveup.semicolonltd.presentation.common

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/**
 * Singleton cache manager for video caching
 * Prevents multiple SimpleCache instances from using the same folder
 */
@UnstableApi
object VideoCacheManager {
    private var cache: SimpleCache? = null
    private const val CACHE_SIZE: Long = 100 * 1024 * 1024 // 100 MB

    @Synchronized
    fun getCache(context: Context): SimpleCache {
        if (cache == null) {
            val cacheFolder = File(context.cacheDir, "video_cache")
            cache = SimpleCache(
                cacheFolder,
                LeastRecentlyUsedCacheEvictor(CACHE_SIZE),
                StandaloneDatabaseProvider(context)
            )
        }
        return cache!!
    }

    @Synchronized
    fun releaseCache() {
        cache?.release()
        cache = null
    }
}
