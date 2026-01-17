//package `in`.devh.wallpaperhelper.worker
//
//import android.app.WallpaperManager
//import android.content.Context
//import android.graphics.BitmapFactory
//import androidx.work.CoroutineWorker
//import androidx.work.WorkerParameters
//import `in`.devh.wallpaperhelper.data.FavoritesManager
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.withContext
//import java.net.URL
//
//class WallpaperChangeWorker(
//    private val context: Context,
//    workerParams: WorkerParameters
//) : CoroutineWorker(context, workerParams) {
//
//    override suspend fun doWork(): Result {
//        val favoritesManager = FavoritesManager(context)
//        val favorites = favoritesManager.getFavorites()
//
//        if (favorites.isEmpty()) {
//            return Result.success() // Nothing to do
//        }
//
//        val randomWallpaper = favorites.random()
//
//        return try {
//            val success = downloadAndSet(randomWallpaper.id)
//            if (success) Result.success() else Result.retry()
//        } catch (e: Exception) {
//            Result.failure()
//        }
//    }
//
//    private suspend fun downloadAndSet(wallpaperId: String): Boolean = withContext(Dispatchers.IO) {
//        try {
//            val url = URL("https://files.devh.in/download/$wallpaperId")
//            val connection = url.openConnection()
//            connection.connect()
//            val inputStream = connection.getInputStream()
//            val bitmap = BitmapFactory.decodeStream(inputStream)
//            inputStream.close()
//
//            if (bitmap != null) {
//                WallpaperManager.getInstance(context).setBitmap(bitmap)
//                true
//            } else {
//                false
//            }
//        } catch (e: Exception) {
//            e.printStackTrace()
//            false
//        }
//    }
//}