# WallpaperHelper

WallpaperHelper is a modern Android application designed to manage, browse, and automatically set wallpapers. Built with the latest Android development standards, it leverages Jetpack Compose for the UI and follows a clean architectural pattern.

## Features

- **Wallpaper Gallery**: Browse a collection of high-quality wallpapers fetched from a remote API.
- **Preview & Set**: Preview wallpapers before applying them to your home or lock screen.
- **Auto-Changer**: Background service to automatically rotate wallpapers periodically.
- **Favorites**: Save your preferred wallpapers for quick access.
- **Material Design**: A modern, clean user interface built with Material 3 components.

## Technical Stack

The project is built using Kotlin and utilizes the following libraries and tools:

- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose (Material 3)
- **Architecture**: MVVM (Model-View-ViewModel) with Repository pattern
- **Asynchronous Processing**: Kotlin Coroutines & Flow
- **Networking**: Retrofit with Moshi for JSON parsing
- **Image Loading**: Coil
- **Pagination**: Paging 3
- **Background Tasks**: WorkManager
- **Dependency Injection**: Manual Dependency Injection (AppContainer)
- **Minimum SDK**: 35

## Getting Started

To build and run this project locally, follow these steps:

1.  **Prerequisites**: Ensure you have Android Studio installed with the latest Android SDK (Target SDK 36).
2.  **Clone the Repository**:
    ```bash
    git clone <repository-url>
    cd WallpaperHelper
    ```
3.  **Open in Android Studio**: Open the project folder in Android Studio.
4.  **Sync Gradle**: Allow the project to sync dependencies.
5.  **Run**: Connect a device or start an emulator and run the `app` configuration.

## Project Structure

- `data`: Handles data sources, including network API definitions, paging sources, and repositories.
- `di`: Contains dependency injection containers.
- `ui`: Contains Jetpack Compose screens, view models, and theme definitions.
- `worker`: Contains background workers for automatic wallpaper changes.
- `util`: Utility classes for wallpaper operations.

## Contributing

Contributions are welcome. If you find a bug or want to suggest a feature, please open an issue or submit a pull request.

## License

This project is open source and available under the MIT License.
