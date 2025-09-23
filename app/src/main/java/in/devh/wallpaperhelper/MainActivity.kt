//package `in`.devh.wallpaperhelper
//
//import android.app.WallpaperManager
//import android.graphics.BitmapFactory
//import android.os.Bundle
//import android.widget.Toast
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import `in`.devh.wallpaperhelper.ui.WallpaperScreen
//import `in`.devh.wallpaperhelper.ui.theme.WallpaperHelperTheme
//import java.io.IOException
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        // Check if launched with `image_path` extra for ADB command support
//        intent.getStringExtra("image_path")?.let { imagePath ->
//            handleAdbMode(imagePath)
//            return // Exit after handling ADB command
//        }
//
//        // Normal UI mode
//        setContent {
//            WallpaperHelperTheme {
//                WallpaperScreen()
//            }
//        }
//    }
//
//    /**
//     * Handles setting the wallpaper directly from an ADB command.
//     * `adb shell am start -n in.devh.wallpaperhelper/.MainActivity -e image_path "/sdcard/Download/my_image.png"`
//     */
//    private fun handleAdbMode(imagePath: String) {
//        try {
//            val bitmap = BitmapFactory.decodeFile(imagePath)
//            if (bitmap != null) {
//                WallpaperManager.getInstance(this).setBitmap(bitmap)
//                Toast.makeText(this, "Wallpaper set via ADB! 🚀", Toast.LENGTH_SHORT).show()
//            } else {
//                Toast.makeText(this, "Error: Could not decode bitmap from path", Toast.LENGTH_LONG).show()
//            }
//        } catch (e: IOException) {
//            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
//        } catch (e: SecurityException) {
//            Toast.makeText(this, "Error: Missing SET_WALLPAPER permission", Toast.LENGTH_LONG).show()
//        }
//        finish() // Close the activity after setting wallpaper
//    }
//}

package `in`.devh.wallpaperhelper

import android.app.Application
import `in`.devh.wallpaperhelper.di.AppContainer

class WallpaperApplications : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}