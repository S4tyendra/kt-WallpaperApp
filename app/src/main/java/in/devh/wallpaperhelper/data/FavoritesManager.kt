package `in`.devh.wallpaperhelper.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import `in`.devh.wallpaperhelper.data.model.WallpaperFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class FavoritesManager(context: Context) {

    private val appContext = context.applicationContext
    private val moshi = Moshi.Builder().build()
    private val favoritesFile = File(appContext.filesDir, "favorites.json")

    private val listType = Types.newParameterizedType(List::class.java, WallpaperFile::class.java)
    private val jsonAdapter = moshi.adapter<List<WallpaperFile>>(listType)

    suspend fun getFavorites(): List<WallpaperFile> = withContext(Dispatchers.IO) {
        if (!favoritesFile.exists()) return@withContext emptyList()
        try {
            val json = favoritesFile.readText()
            jsonAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addFavorite(wallpaper: WallpaperFile) = withContext(Dispatchers.IO) {
        val currentFavorites = getFavorites().toMutableList()
        if (!currentFavorites.any { it.id == wallpaper.id }) {
            currentFavorites.add(wallpaper)
            saveFavorites(currentFavorites)
        }
    }

    suspend fun removeFavorite(wallpaperId: String) = withContext(Dispatchers.IO) {
        val currentFavorites = getFavorites().toMutableList()
        currentFavorites.removeAll { it.id == wallpaperId }
        saveFavorites(currentFavorites)
    }

    suspend fun isFavorite(wallpaperId: String): Boolean {
        return getFavorites().any { it.id == wallpaperId }
    }

    private fun saveFavorites(favorites: List<WallpaperFile>) {
        val json = jsonAdapter.toJson(favorites)
        favoritesFile.writeText(json)
    }
}