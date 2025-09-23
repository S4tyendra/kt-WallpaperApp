package `in`.devh.wallpaperhelper.data.repository

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import `in`.devh.wallpaperhelper.data.WallpaperPagingSource
import `in`.devh.wallpaperhelper.data.model.WallpaperFile
import `in`.devh.wallpaperhelper.data.network.WallpaperApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class WallpaperRepository(private val api: WallpaperApi) {

    fun getWallpapers(): Flow<PagingData<WallpaperFile>> {
        return Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 5),
            pagingSourceFactory = { WallpaperPagingSource(api) }
        ).flow
    }

    suspend fun downloadAndSetWallpaper(
        context: Context,
        wallpaperId: String,
        progressFlow: MutableSharedFlow<Float>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://files.devh.in/download/$wallpaperId")
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            val fileLength = connection.contentLength
            val input = connection.inputStream
            val tempFile = File(context.cacheDir, "temp_wallpaper.jpg")
            val output = FileOutputStream(tempFile)

            val buffer = ByteArray(4096)
            var total: Long = 0
            var count: Int

            while (input.read(buffer).also { count = it } != -1) {
                total += count
                if (fileLength > 0) {
                    progressFlow.emit(total.toFloat() / fileLength)
                }
                output.write(buffer, 0, count)
            }
            output.close()
            input.close()

            val bitmap = BitmapFactory.decodeFile(tempFile.absolutePath)
            if (bitmap != null) {
                WallpaperManager.getInstance(context).setBitmap(bitmap)
                tempFile.delete()
                Result.success(Unit)
            } else {
                tempFile.delete()
                Result.failure(Exception("Failed to decode bitmap"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}