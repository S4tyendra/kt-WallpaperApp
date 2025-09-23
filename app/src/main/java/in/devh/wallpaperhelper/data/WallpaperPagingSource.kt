package `in`.devh.wallpaperhelper.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import `in`.devh.wallpaperhelper.data.model.WallpaperFile
import `in`.devh.wallpaperhelper.data.network.WallpaperApi

class WallpaperPagingSource(
    private val api: WallpaperApi
) : PagingSource<String, WallpaperFile>() {
    // ... (Your PagingSource code is fine, no changes needed here)
    override fun getRefreshKey(state: PagingState<String, WallpaperFile>): String? = null

    override suspend fun load(params: LoadParams<String>): LoadResult<String, WallpaperFile> {
        return try {
            val response = api.getWallpapers(pageToken = params.key)
            LoadResult.Page(
                data = response.files,
                prevKey = null,
                nextKey = if (response.hasMore) response.nextPageToken else null
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}