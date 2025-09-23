package `in`.devh.wallpaperhelper.data.network

import `in`.devh.wallpaperhelper.data.model.WallpaperResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WallpaperApi {
    @GET("WALLPAPERS")
    suspend fun getWallpapers(
        @Query("pageToken") pageToken: String? = null
    ): WallpaperResponse
}