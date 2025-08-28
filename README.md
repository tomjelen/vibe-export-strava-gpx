# Strava GPX Exporter for Android

A simple Android app that downloads GPX files from Strava route URLs and opens them with external apps like Komoot, weather forecasting apps, or other GPS applications.

**WARNING!**

This app is 100% vibe-coded via claude-code. I have no idea about Android development or the Java eco-system in general. This has just been done via prompting and no actual code reviewing. Could be cancer to your device. Install at own risk :)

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

1. **Configure Strava API (Required)**
   - Go to https://www.strava.com/settings/api and create a new app
   - Set **Authorization Callback Domain** to: `com.example.stravagpxexporter`
   - Copy your **Client ID**
   - Edit `app/build.gradle` and replace `YOUR_STRAVA_CLIENT_ID` with your Client ID:
     ```gradle
     buildConfigField "String", "STRAVA_CLIENT_ID", '"your_actual_client_id"'
     ```

2. **Clone/Download the project**
   ```bash
   cd /home/jelen/code/jelen/vibe-export-strava-gpx
   ```

3. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing project"
   - Navigate to the project directory and select it
   - Wait for Gradle sync to complete

4. **Build the project**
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
2. **Tap "Connect to Strava"** and authorize the app
3. **Copy a Strava route URL** (e.g., `https://www.strava.com/routes/123456789`)
4. **Paste the URL** into the text field in the app
5. **Tap "Download GPX"** - the app will download the GPX file
6. **Tap "Open GPX File"** to launch the "Open with..." dialog
7. **Select your preferred app** (Komoot, weather apps, etc.)

## Supported URL Formats

The app supports standard Strava route URLs:
- `https://www.strava.com/routes/123456789`
- `https://strava.com/routes/123456789`

## Troubleshooting

### Common Issues

**"Authentication cancelled or failed"**
- Make sure you complete the Strava login process
- Check your internet connection
- Try disconnecting and reconnecting to Strava

**"Invalid GPX file received"**
- The Strava route might be private and you don't have access
- Ensure you're connected to Strava first
- Try with a different route URL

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

### Security & Authentication
- **OAuth 2.0 with PKCE** for secure Strava authentication
- **Android Keystore** for encrypted token storage
- Minimal permissions (read-only access to your routes)
- Tokens automatically expire and refresh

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
