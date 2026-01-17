package `in`.devh.wallpaperhelper.di

import android.content.Context
import `in`.devh.wallpaperhelper.data.network.WallpaperApi
import `in`.devh.wallpaperhelper.data.repository.WallpaperRepository
import `in`.devh.wallpaperhelper.data.repository.FavoritesRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

// Manual DI container for the app
class AppContainer(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://files.devh.in/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val wallpaperApi: WallpaperApi = retrofit.create(WallpaperApi::class.java)

    // The repository is the single source of truth for data.
    val wallpaperRepository: WallpaperRepository by lazy {
        WallpaperRepository(wallpaperApi)
    }

    val favoritesRepository = FavoritesRepository(context)
}