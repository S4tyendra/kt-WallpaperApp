package `in`.devh.wallpaperhelper.ui

import android.Manifest
import android.app.WallpaperManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import `in`.devh.wallpaperhelper.data.FavoritesManager
import `in`.devh.wallpaperhelper.data.model.WallpaperFile
import `in`.devh.wallpaperhelper.data.repository.WallpaperRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

// UI State data class
data class WallpaperUiState(
    val selectedImageUri: Uri? = null,
    val permissionGranted: Boolean = false,
    val isSettingWallpaper: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val userMessage: String? = null
)

class WallpaperViewModel(private val repository: WallpaperRepository? = null, private val favoritesManager: FavoritesManager) : ViewModel() {

    // Wallpapers from the repository (for gallery functionality)
    val wallpapers = repository?.getWallpapers()?.cachedIn(viewModelScope)

    private val _uiState = MutableStateFlow(WallpaperUiState())
    val uiState: StateFlow<WallpaperUiState> = _uiState.asStateFlow()

    // Use a SharedFlow for progress to avoid conflation issues with StateFlow
    private val downloadProgressFlow = MutableSharedFlow<Float>()

    init {
        // Collect progress updates from the repository if available
        if (repository != null) {
            viewModelScope.launch {
                downloadProgressFlow.collect { progress ->
                    _uiState.update { it.copy(downloadProgress = progress) }
                }
            }
        }
    }
    suspend fun isFavorite(wallpaperId: String): Boolean {
        return favoritesManager.isFavorite(wallpaperId)
    }
    fun toggleFavorite(wallpaperId: String, wallpaperName: String) {
        viewModelScope.launch {
            if (favoritesManager.isFavorite(wallpaperId)) {
                favoritesManager.removeFavorite(wallpaperId)
            } else {
                // We need the full WallpaperFile object. For simplicity, we create it here.
                // A better approach would be to pass the whole object from the screen.
                favoritesManager.addFavorite(WallpaperFile(id = wallpaperId))
            }
            // You might want to update a UI state here to force the icon to recompose immediately
        }
    }


    // Repository-based wallpaper setting (for gallery functionality)
    fun setWallpaper(context: Context, wallpaperId: String) {
        repository?.let { repo ->
            viewModelScope.launch {
                _uiState.update { it.copy(isDownloading = true, downloadProgress = 0f) }

                val result = repo.downloadAndSetWallpaper(context, wallpaperId, downloadProgressFlow)

                val message = if (result.isSuccess) "Wallpaper set successfully! 🎉" else "Failed to set wallpaper 😔"
                _uiState.update { it.copy(isDownloading = false, userMessage = message) }
            }
        }
    }

    // Local image selection functionality
    fun checkInitialPermission(context: Context) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED

        _uiState.update { it.copy(permissionGranted = hasPermission) }
    }

    fun onPermissionResult(isGranted: Boolean) {
        _uiState.update { it.copy(permissionGranted = isGranted) }
    }

    fun onImageSelected(uri: Uri?) {
        _uiState.update { it.copy(selectedImageUri = uri) }
    }

    fun onSetWallpaperClicked(context: Context) {
        val imageUri = uiState.value.selectedImageUri ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSettingWallpaper = true) }

            try {
                val success = setWallpaperFromUri(context, imageUri)
                val message = if (success) {
                    "Wallpaper set successfully! 🎉"
                } else {
                    "Failed to set wallpaper 😔"
                }
                _uiState.update { it.copy(isSettingWallpaper = false, userMessage = message) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSettingWallpaper = false,
                        userMessage = "Error: ${e.message} 😔"
                    )
                }
            }
        }
    }

    private suspend fun setWallpaperFromUri(context: Context, uri: Uri): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val wallpaperManager = WallpaperManager.getInstance(context)
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    wallpaperManager.setBitmap(bitmap)
                    true
                }
            } catch (_: IOException) {
                false
            } catch (_: SecurityException) {
                false
            } ?: false
        }
    }

    fun userMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }

    // ViewModel Factory to allow passing dependencies
    companion object {
        fun provideFactory(repository: WallpaperRepository, favoritesManager: FavoritesManager): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WallpaperViewModel(repository,favoritesManager) as T
                }
            }
    }
}