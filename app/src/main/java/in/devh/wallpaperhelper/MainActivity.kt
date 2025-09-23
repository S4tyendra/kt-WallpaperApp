package `in`.devh.wallpaperhelper

import android.Manifest
import android.app.WallpaperManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import `in`.devh.wallpaperhelper.ui.theme.WallpaperHelperTheme
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Prioritize handling the intent from ADB for direct wallpaper setting
        val imagePath = intent.getStringExtra("image_path")
        if (!imagePath.isNullOrEmpty()) {
            setWallpaperFromPath(this, imagePath)
            finish() // Quit after the work is done
            return
        }

        setContent {
            WallpaperHelperTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WallpaperScreen()
                }
            }
        }
    }
}

// The main UI of the application
@Composable
fun WallpaperScreen() {
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // Determine the correct permission to request based on Android version
    val storagePermission =
        Manifest.permission.READ_MEDIA_IMAGES

    // State to track if the permission has been granted
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, storagePermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Launcher for the photo picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUri = uri
        }
    }

    // Launcher for the permission request
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            // Permission granted, user can now select an image
            Toast.makeText(context, "Permission granted!", Toast.LENGTH_SHORT).show()
        } else {
            // Permission denied, inform the user
            Toast.makeText(context, "Permission denied. Cannot select images.", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Wallpaper Helper",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (hasPermission) {
            // If permission is granted, show image selection UI
            Button(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Select Image from Gallery")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Display the selected image preview
            imageUri?.let { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Selected Wallpaper Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Button to set the selected image as wallpaper
                Button(
                    onClick = { setWallpaperFromUri(context, uri) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = true
                ) {
                    Text(text = "Set as Wallpaper")
                }
            }
        } else {
            // If permission is not granted, show the request UI
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Permission Required",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This app needs permission to access your photos to set a wallpaper.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { permissionLauncher.launch(storagePermission) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(text = "Grant Permission")
                    }
                }
            }
        }
    }
}

// Function to set wallpaper from a URI (from photo picker)
private fun setWallpaperFromUri(context: Context, uri: Uri) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        setBitmapAsWallpaper(context, bitmap)
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error setting wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

// Function to set wallpaper from a file path (from ADB command)
private fun setWallpaperFromPath(context: Context, imagePath: String) {
    try {
        val bitmap = BitmapFactory.decodeFile(imagePath)
        setBitmapAsWallpaper(context, bitmap)
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error setting wallpaper from path: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

// Core logic to set a bitmap as the wallpaper
private fun setBitmapAsWallpaper(context: Context, bitmap: Bitmap?) {
    if (bitmap == null) {
        Toast.makeText(context, "Error: Could not decode image.", Toast.LENGTH_LONG).show()
        return
    }

    try {
        val wallpaperManager = WallpaperManager.getInstance(context)
        wallpaperManager.setBitmap(bitmap)
        Toast.makeText(context, "Wallpaper set successfully!", Toast.LENGTH_SHORT).show()
    } catch (e: IOException) {
        e.printStackTrace()
        Toast.makeText(context, "Error setting wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
    } catch (e: SecurityException) {
        e.printStackTrace()
        Toast.makeText(context, "Error: Missing SET_WALLPAPER permission.", Toast.LENGTH_LONG).show()
    }
}

// A simple preview for the Compose UI in Android Studio
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    WallpaperHelperTheme {
        WallpaperScreen()
    }
}
