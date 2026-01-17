package `in`.devh.wallpaperhelper.data

import android.content.Context
import `in`.devh.wallpaperhelper.data.model.WallpaperFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class FavoritesManager(context: Context) {

    private val appContext = context.applicationContext
    private val favoritesFile = File(appContext.filesDir, "favorites.json")

    suspend fun getFavorites(): List<WallpaperFile> = withContext(Dispatchers.IO) {
        if (!favoritesFile.exists()) return@withContext emptyList()
        try {
            val json = favoritesFile.readText()
            val jsonArray = JSONArray(json)
            val favorites = mutableListOf<WallpaperFile>()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val id = jsonObject.getString("id")
                favorites.add(WallpaperFile(id = id))
            }
            favorites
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
        val jsonArray = JSONArray()
        favorites.forEach { wallpaper ->
            val jsonObject = JSONObject()
            jsonObject.put("id", wallpaper.id)
            jsonArray.put(jsonObject)
        }
        favoritesFile.writeText(jsonArray.toString())
    }
}