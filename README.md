# Strava GPX Exporter for Android

A simple Android app that downloads GPX files from Strava route URLs and opens them with external apps like Komoot, weather forecasting apps, or other GPS applications.

## Features

- Simple, clean interface with Material Design 3
- Paste Strava route URLs to download GPX files
- Automatic file handling and external app integration
- Works with public Strava routes
- Supports Android 8.0+ (API 26+)

## Setup and Installation

### Prerequisites

- Android Studio (latest version recommended)
- Android device or emulator running Android 8.0+ (API 26+)
- Internet connection for downloading GPX files

### Building the App

1. **Clone/Download the project**
   ```bash
   cd /home/jelen/code/jelen/export-strava-gpx
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing project"
   - Navigate to the project directory and select it
   - Wait for Gradle sync to complete

3. **Build the project**
   - In Android Studio, go to Build → Make Project (Ctrl+F9)
   - Or use the terminal: `./gradlew build`

### Installing on Your Pixel 8

#### Option 1: USB Debugging (Recommended)

1. **Enable Developer Options on your Pixel 8:**
   - Go to Settings → About phone
   - Tap "Build number" 7 times until you see "You are now a developer!"

2. **Enable USB Debugging:**
   - Go to Settings → System → Developer options
   - Enable "USB debugging"

3. **Connect and Install:**
   ```bash
   # Connect your Pixel 8 via USB
   # In Android Studio, click the green "Run" button
   # Or use terminal:
   ./gradlew installDebug
   ```

#### Option 2: APK Installation

1. **Build APK:**
   ```bash
   ./gradlew assembleDebug
   ```
   The APK will be created at: `app/build/outputs/apk/debug/app-debug.apk`

2. **Transfer to phone:**
   - Copy the APK file to your Pixel 8
   - Enable "Install unknown apps" for your file manager in Settings
   - Tap the APK file to install

## Usage

1. **Open the app** on your Pixel 8
2. **Copy a Strava route URL** (e.g., `https://www.strava.com/routes/123456789`)
3. **Paste the URL** into the text field in the app
4. **Tap "Download GPX"** - the app will download the GPX file
5. **Tap "Open GPX File"** to launch the "Open with..." dialog
6. **Select your preferred app** (Komoot, weather apps, etc.)

## Supported URL Formats

The app supports standard Strava route URLs:
- `https://www.strava.com/routes/123456789`
- `https://strava.com/routes/123456789`

## Troubleshooting

### Common Issues

**"Invalid GPX file received"**
- The Strava route might be private
- Try with a public route URL
- Some routes may require Strava authentication

**"Network error"**
- Check your internet connection
- Ensure the Strava URL is valid and accessible

**"Error opening file"**
- Make sure you have apps installed that can handle GPX files
- Try installing Komoot or other GPS apps first

### Building Issues

**Gradle sync failed:**
```bash
# Clean and rebuild
./gradlew clean
./gradlew build
```

**SDK/NDK issues:**
- Ensure you have Android SDK 34+ installed in Android Studio
- Update Gradle plugin if needed

## Technical Details

### Architecture
- **MVVM pattern** with ViewModel and LiveData
- **Kotlin** for all application code
- **Material Design 3** components
- **OkHttp** for network requests
- **Coroutines** for asynchronous operations

### File Storage
- GPX files are saved to `Android/data/com.example.stravagpxexporter/files/downloads/`
- Uses scoped storage for Android 10+ compatibility
- Files are shared using FileProvider for security

### Permissions
- `INTERNET` - Required for downloading GPX files
- `ACCESS_NETWORK_STATE` - Check network connectivity
- `WRITE_EXTERNAL_STORAGE` - Only for Android 9 and below

## Development

### Project Structure
```
app/src/main/
├── java/com/example/stravagpxexporter/
│   ├── MainActivity.kt          # Main UI controller
│   ├── MainViewModel.kt         # Business logic and state management
│   ├── StravaGpxService.kt      # Network service for downloading GPX
│   └── UiState.kt              # UI state definitions
├── res/
│   ├── layout/activity_main.xml # Main UI layout
│   ├── values/                  # Strings, colors, themes
│   └── xml/file_paths.xml      # FileProvider configuration
└── AndroidManifest.xml         # App configuration and permissions
```

### Key Components

**MainActivity.kt** - Handles UI interactions and lifecycle
**MainViewModel.kt** - Manages app state and business logic  
**StravaGpxService.kt** - Downloads GPX files from Strava URLs
**UiState.kt** - Defines different UI states (loading, success, error)

### Testing URLs

Use these public Strava routes for testing:
- Look for public routes on the Strava website
- Make sure the route has a numeric ID in the URL

## License

This project is for personal use and educational purposes. Ensure compliance with Strava's Terms of Service when using their data.