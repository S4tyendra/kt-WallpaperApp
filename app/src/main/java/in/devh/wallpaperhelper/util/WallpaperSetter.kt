package `in`.devh.wallpaperhelper.util

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object WallpaperSetter {

    /**
     * Sets the device wallpaper from a given content URI.
     * Runs on the IO dispatcher to avoid blocking the main thread.
     * @return A Result object indicating success or failure.
     */
    suspend fun setWallpaperFromUri(context: Context, uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (bitmap != null) {
                val wallpaperManager = WallpaperManager.getInstance(context)
                wallpaperManager.setBitmap(bitmap)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to decode bitmap from URI."))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}