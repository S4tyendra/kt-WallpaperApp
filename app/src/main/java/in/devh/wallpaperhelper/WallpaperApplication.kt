package `in`.devh.wallpaperhelper

import android.app.Application
import `in`.devh.wallpaperhelper.di.AppContainer

class WallpaperApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}