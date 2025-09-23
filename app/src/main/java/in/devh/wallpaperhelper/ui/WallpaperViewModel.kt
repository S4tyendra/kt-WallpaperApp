package `in`.devh.wallpaperhelper.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import `in`.devh.wallpaperhelper.data.repository.WallpaperRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// UI State data class
data class WallpaperUiState(
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val userMessage: String? = null
)

class WallpaperViewModel(private val repository: WallpaperRepository) : ViewModel() {

    // Wallpapers from the repository
    val wallpapers = repository.getWallpapers().cachedIn(viewModelScope)

    private val _uiState = MutableStateFlow(WallpaperUiState())
    val uiState: StateFlow<WallpaperUiState> = _uiState.asStateFlow()

    // Use a SharedFlow for progress to avoid conflation issues with StateFlow
    private val downloadProgressFlow = MutableSharedFlow<Float>()

    init {
        // Collect progress updates from the repository
        viewModelScope.launch {
            downloadProgressFlow.collect { progress ->
                _uiState.update { it.copy(downloadProgress = progress) }
            }
        }
    }

    fun setWallpaper(context: Context, wallpaperId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDownloading = true, downloadProgress = 0f) }

            val result = repository.downloadAndSetWallpaper(context, wallpaperId, downloadProgressFlow)

            val message = if (result.isSuccess) "Wallpaper set successfully! 🎉" else "Failed to set wallpaper 😔"
            _uiState.update { it.copy(isDownloading = false, userMessage = message) }
        }
    }

    fun userMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }

    // ViewModel Factory to allow passing dependencies
    companion object {
        fun provideFactory(repository: WallpaperRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WallpaperViewModel(repository) as T
                }
            }
    }
}