package `in`.devh.wallpaperhelper.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WallpaperFile(
    val id: String,
    val name: String
)

@JsonClass(generateAdapter = true)
data class WallpaperResponse(
    val files: List<WallpaperFile>,
    val nextPageToken: String?,
    val hasMore: Boolean
)