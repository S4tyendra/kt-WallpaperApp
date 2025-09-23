package `in`.devh.wallpaperhelper.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import `in`.devh.wallpaperhelper.WallpaperApplication
import `in`.devh.wallpaperhelper.ui.gallery.GalleryScreen
import `in`.devh.wallpaperhelper.ui.preview.PreviewScreen

@Composable
fun WallpaperApp() {
    val navController = rememberNavController()
    // Get the DI container from the Application
    val appContainer = (navController.context.applicationContext as WallpaperApplication).container

    // Create the ViewModel using our factory
    val viewModel: WallpaperViewModel = viewModel(
        factory = WallpaperViewModel.provideFactory(appContainer.wallpaperRepository, appContainer.favoritesRepository)
    )

    NavHost(navController = navController, startDestination = "gallery") {
        composable("gallery") {
            GalleryScreen(
                viewModel = viewModel,
                onWallpaperClick = { wallpaper ->
                    navController.navigate("preview/${wallpaper.id}")
                }
            )
        }
        composable("preview/{wallpaperId}") { backStackEntry ->
            val wallpaperId = backStackEntry.arguments?.getString("wallpaperId") ?: ""
            PreviewScreen(
                wallpaperId = wallpaperId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}