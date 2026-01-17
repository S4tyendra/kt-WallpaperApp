package `in`.devh.wallpaperhelper.data.repository

import android.content.Context
import `in`.devh.wallpaperhelper.data.FavoritesManager
import `in`.devh.wallpaperhelper.data.model.WallpaperFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavoritesRepository(context: Context) {
    private val favoritesManager = FavoritesManager(context)
    private val _favoritesFlow = MutableStateFlow<List<WallpaperFile>>(emptyList())
    val favoritesFlow: Flow<List<WallpaperFile>> = _favoritesFlow.asStateFlow()

    suspend fun getFavorites(): List<WallpaperFile> {
        val favorites = favoritesManager.getFavorites()
        _favoritesFlow.value = favorites
        return favorites
    }

    suspend fun addFavorite(wallpaper: WallpaperFile) {
        favoritesManager.addFavorite(wallpaper)
        _favoritesFlow.value = favoritesManager.getFavorites()
    }

    suspend fun removeFavorite(wallpaperId: String) {
        favoritesManager.removeFavorite(wallpaperId)
        _favoritesFlow.value = favoritesManager.getFavorites()
    }

    suspend fun isFavorite(wallpaperId: String): Boolean {
        return favoritesManager.isFavorite(wallpaperId)
    }

    suspend fun toggleFavorite(wallpaper: WallpaperFile) {
        if (isFavorite(wallpaper.id)) {
            removeFavorite(wallpaper.id)
        } else {
            addFavorite(wallpaper)
        }
    }
}
