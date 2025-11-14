# Claude Instructions for Vibe Export Strava GPX

## Project Overview

**Vibe Export Strava GPX** is an Android application that downloads GPX files from Strava route URLs and enables users to open them in external apps (Komoot, weather apps, GPS apps). This app addresses a missing feature in the official Strava Android app.

**Warning**: This codebase is entirely "vibe-coded" via AI assistance without formal code review. Development follows an experimental, fast-iteration approach.

### Core Purpose
- Accept Strava route/activity URLs (including mobile app shared links and group event URLs)
- Download GPX files via authenticated Strava API calls
- Enable seamless file handoff to external apps via Android's "Open With" dialog

## Documentation Organization

### Primary Documentation (User-Facing)
- **SPECIFICATION.md** - Core project requirements and functionality (keep focused and minimal)
- **README.md** - User-facing setup, installation, and usage instructions
- **SETUP.md** - Detailed setup instructions for developers and end users
- **SETUP_TESTING.md** - Testing procedures and validation steps
- **TESTING_URLS.md** - Test URLs and scenarios

### Claude Context Files (AI Assistant Reference)
- **claude-notes/** - Implementation details, lessons learned, and development principles
  - `README.md` - Overview of the claude-notes structure
  - `development-principles.md` - Core architectural decisions and patterns
  - `android-patterns.md` - Android-specific build and development patterns
  - `OAUTH_IMPLEMENTATION_NOTES.md` - OAuth flow implementation details
  - `SECURITY_NOTES.md` - Security considerations and implementations
  - `implementation-improvements.md` - Future enhancements and technical debt
  - `strava-api-limits.md` - API rate limits and scaling considerations

**Important**: When updating requirements:
1. Update SPECIFICATION.md for core feature changes
2. Update claude-notes/ for implementation details and lessons learned
3. Keep separation between "what" (SPECIFICATION.md) and "how/why" (claude-notes/)
4. Regularly clean up claude-notes/ to remove outdated information

## Codebase Structure

```
vibe-export-strava-gpx/
├── app/
│   ├── build.gradle                      # App-level dependencies and configuration
│   └── src/main/
│       ├── java/com/example/stravagpxexporter/
│       │   ├── MainActivity.kt           # Main UI controller, handles lifecycle & OAuth
│       │   ├── MainViewModel.kt          # Business logic & state management (MVVM)
│       │   ├── StravaGpxService.kt       # GPX download service with auth
│       │   ├── StravaAuthService.kt      # OAuth 2.0 + PKCE authentication
│       │   ├── TokenStorage.kt           # Secure token storage (Android Keystore)
│       │   └── UiState.kt               # Sealed class for UI state management
│       ├── res/
│       │   ├── layout/activity_main.xml  # Main UI layout (Material Design 3)
│       │   ├── values/                   # Strings, colors, themes
│       │   └── xml/file_paths.xml       # FileProvider configuration
│       └── AndroidManifest.xml          # App permissions and intent filters
├── build.gradle                          # Project-level Gradle configuration
├── gradle.properties                     # Gradle build properties
├── local.properties.example              # Example for local secrets configuration
├── settings.gradle                       # Gradle module settings
└── [documentation files]
```

### Key Source Files

1. **MainActivity.kt** (~200 lines)
   - Entry point and UI controller
   - Handles OAuth redirect callbacks
   - View binding and lifecycle management
   - Opens downloaded GPX files with external apps

2. **MainViewModel.kt** (~150 lines)
   - MVVM architecture pattern
   - Manages authentication state
   - Orchestrates download flow
   - Error handling and state transitions

3. **StravaGpxService.kt** (~250 lines)
   - Downloads GPX from Strava API endpoints
   - Handles authenticated requests
   - Supports routes, activities, and mobile share links
   - Follows redirects for mobile URLs

4. **StravaAuthService.kt** (~180 lines)
   - OAuth 2.0 with PKCE implementation
   - Token exchange and refresh
   - Mobile authorization endpoints
   - PKCE code verifier/challenge generation

5. **TokenStorage.kt** (~130 lines)
   - Android Keystore integration
   - AES-256-GCM encryption
   - Secure token persistence

## Architecture & Technologies

### Android Stack
- **Target SDK**: 36 (Android 14+)
- **Minimum SDK**: 26 (Android 8.0+)
- **Language**: Kotlin 2.2.0
- **Build System**: Gradle 8.9.1 with AGP 8.9.1
- **JVM Target**: Java 11

### Architecture Pattern
- **MVVM** (Model-View-ViewModel)
  - MainActivity (View) observes MainViewModel (ViewModel)
  - Services (Model) handle business logic and data operations
  - LiveData for reactive state updates

### Key Dependencies
```gradle
// Android Core
androidx.core:core-ktx:1.17.0
androidx.appcompat:appcompat:1.7.1
com.google.android.material:material:1.12.0  // Material Design 3
androidx.constraintlayout:constraintlayout:2.2.1

// Lifecycle & Architecture
androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.2
androidx.lifecycle:lifecycle-livedata-ktx:2.9.2
androidx.activity:activity-ktx:1.10.1

// Networking
com.squareup.okhttp3:okhttp:5.1.0
com.squareup.okhttp3:logging-interceptor:5.1.0

// Async & Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2

// OAuth & Security
androidx.browser:browser:1.9.0          // Custom Tabs for OAuth
androidx.security:security-crypto:1.1.0  // EncryptedSharedPreferences
```

### Strava API Integration

#### OAuth Flow
1. User taps "Connect to Strava"
2. App generates PKCE code verifier and challenge
3. Opens Custom Tabs with Strava mobile authorization URL
4. User authenticates in browser
5. Strava redirects to `stravaexporter://stravaexporter` with auth code
6. App exchanges code for access token using PKCE verifier
7. Token stored securely in Android Keystore

#### API Endpoints Used
- **Auth**: `https://www.strava.com/oauth/mobile/authorize`
- **Token Exchange**: `https://www.strava.com/oauth/token`
- **Route GPX**: `https://www.strava.com/api/v3/routes/{id}/export_gpx`
- **Activity GPX**: `https://www.strava.com/api/v3/activities/{id}/export_gpx`
- **Mobile Shared Links**: `https://strava.app.link/*` (redirects resolved)
- **Group Events**: `https://www.strava.com/clubs/.../group_events/...`

#### Rate Limits
- 15-minute limit: 100 requests
- Daily limit: 1,000 requests
- Sufficient for personal use; requires API approval for public distribution

## Configuration & Secrets Management

### Build Configuration Pattern
All configuration variables are centralized in `app/build.gradle` using `buildConfigField`:

```gradle
buildConfigField "String", "STRAVA_CLIENT_ID", "\"${localProperties.getProperty('STRAVA_CLIENT_ID', 'YOUR_CLIENT_ID')}\""
buildConfigField "String", "STRAVA_CLIENT_SECRET", "\"${localProperties.getProperty('STRAVA_CLIENT_SECRET', 'YOUR_CLIENT_SECRET')}\""
buildConfigField "String", "STRAVA_REDIRECT_URI", '"stravaexporter://stravaexporter"'
```

### Local Secrets Setup
1. Copy `local.properties.example` to `local.properties`
2. Add Strava API credentials:
   ```properties
   STRAVA_CLIENT_ID=your_client_id_here
   STRAVA_CLIENT_SECRET=your_client_secret_here
   ```
3. `local.properties` is gitignored (contains secrets)

### Important Build Configuration
- **BuildConfig must be explicitly enabled** in AGP 8.0+:
  ```gradle
  buildFeatures {
      viewBinding true
      buildConfig true  // Required for buildConfigField
  }
  ```

## Development Workflows

### Building the App

#### Prerequisites
- Android Studio (latest version)
- JDK 17+ (Android Studio bundles its own)
- Strava API credentials (create app at https://www.strava.com/settings/api)

#### Initial Setup
```bash
# 1. Clone/navigate to project
cd /home/user/vibe-export-strava-gpx

# 2. Configure Strava API credentials
cp local.properties.example local.properties
# Edit local.properties and add your STRAVA_CLIENT_ID and STRAVA_CLIENT_SECRET

# 3. Build via Gradle
./gradlew clean build

# Or use Android Studio sync (more reliable for missing gradle wrapper)
```

#### Building APK
```bash
# Debug APK (for testing)
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Release APK (requires signing configuration)
./gradlew assembleRelease
```

### Installing on Device

#### USB Debugging (Recommended)
```bash
# Enable Developer Options on Android device:
# Settings → About phone → Tap "Build number" 7 times

# Enable USB debugging:
# Settings → System → Developer options → USB debugging

# Install via Gradle
./gradlew installDebug

# Or use Android Studio "Run" button
```

#### Manual APK Installation
```bash
./gradlew assembleDebug
# Transfer app/build/outputs/apk/debug/app-debug.apk to device
# Enable "Install unknown apps" for file manager
# Tap APK to install
```

### Git Workflow

**Current Branch**: `claude/claude-md-mhypkxqtg7wb0jaq-017ionimo2BEVVbwyA9qpe8J`

#### Branch Naming Convention
- All development branches must start with `claude/`
- Branch name must end with matching session ID
- Pushing to incorrectly named branches will fail with 403

#### Git Operations Best Practices
```bash
# Always use -u flag for push
git push -u origin claude/[session-id]

# Network failure retry logic (exponential backoff: 2s, 4s, 8s, 16s)
# Retry up to 4 times for push/fetch/pull operations

# Fetch specific branches (preferred)
git fetch origin claude/[session-id]

# Pull specific branches
git pull origin claude/[session-id]
```

#### Commit Guidelines
- Create commits only when explicitly requested by user
- Follow Git Safety Protocol:
  - NEVER update git config
  - NEVER run destructive commands (force push, hard reset) without explicit request
  - NEVER skip hooks (--no-verify, --no-gpg-sign)
  - NEVER force push to main/master
  - Avoid `git commit --amend` unless explicitly requested or adding pre-commit hook edits

### Testing

#### Manual Testing Flow
1. Open app on device
2. Tap "Connect to Strava" → complete OAuth
3. Paste test URL from TESTING_URLS.md
4. Tap "Download GPX"
5. Verify file downloads successfully
6. Tap "Open GPX File"
7. Verify external app picker appears
8. Open in Komoot/GPS app
9. Verify GPX file loads correctly

#### Test URL Types
- Standard routes: `https://www.strava.com/routes/123456789`
- Mobile shared links: `https://strava.app.link/...`
- Group event routes: `https://www.strava.com/clubs/.../group_events/...`

## Key Android Development Patterns

### 1. BuildConfig Pattern
- **Modern AGP disables BuildConfig by default** (APK size optimization)
- Must explicitly enable when using `buildConfigField`
- Access via `BuildConfig.STRAVA_CLIENT_ID` in code

### 2. Gradle Wrapper Reliability
- Android Studio sync is most reliable for missing gradle-wrapper.jar
- IDE handles Android build complexities better than manual fixes

### 3. Resource File Validation
- Android XML resources require valid XML syntax (not HTML encoding)
- Android toolchain is strict about XML correctness

### 4. Java Version Dependencies
- Modern AGP requires Java 17+
- Android Studio bundles its own runtime to avoid version conflicts
- Use IDE for builds when CLI has version mismatches

### 5. OAuth Distribution Model
- **Single app model**: Developer creates one Strava API application
- All users authorize the same app (standard mobile OAuth pattern)
- Client ID embedded in app (not secret for mobile OAuth with PKCE)
- No client secret stored (PKCE eliminates requirement)

## Security Considerations

### OAuth 2.0 with PKCE
- PKCE (Proof Key for Code Exchange) for mobile security
- Client ID embedded in app (standard mobile practice)
- No client secret stored (PKCE eliminates this requirement)
- Custom scheme: `stravaexporter://stravaexporter`

### Token Storage
- Android Keystore for hardware-backed encryption when available
- AES-256-GCM encryption
- Tokens isolated per device
- Automatic expiration and refresh

### Permissions
- `INTERNET` - Required for API calls
- `ACCESS_NETWORK_STATE` - Network connectivity checks
- `WRITE_EXTERNAL_STORAGE` - Only for Android 9 and below
- Minimal Strava scope: `read` and `activity:read` only (no write permissions)

### File Sharing
- FileProvider for secure file sharing
- Scoped storage for Android 10+ compatibility
- GPX files saved to app-specific directory: `Android/data/com.example.stravagpxexporter/files/downloads/`

## Error Handling Patterns

### Network Errors
- Check network connectivity before API calls
- Retry logic for transient failures
- User-friendly error messages

### Authentication Errors
- Handle token expiration (401 responses)
- Automatic token refresh
- Clear "Connect to Strava" prompt when unauthenticated

### API Errors
- Invalid URLs (parse errors)
- Route not found (404)
- Access denied (403) - private routes
- Rate limit exceeded (429)

### File Errors
- Storage permission issues
- Invalid GPX response
- File write failures

## Development Principles

### 1. Configuration Management
Centralize configuration in `build.gradle` using `buildConfigField` rather than hardcoded strings throughout codebase.

### 2. OAuth Distribution Model
Use single app model: developer creates one Strava API application that all users authorize, rather than requiring each user to create their own API app.

### 3. Documentation Organization
- Keep main docs (README.md, SPECIFICATION.md) focused on core requirements
- Use claude-notes/ for implementation context and lessons learned
- Regularly clean up claude-notes/ to remove outdated information

### 4. Minimal Dependencies
Keep dependencies minimal but include essential libraries (OkHttp for networking, Material Design 3, security-crypto).

### 5. User Experience First
- Simple, clean Material Design 3 interface
- One-tap workflow: paste URL → download → open
- Clear authentication state
- Helpful error messages

## Future Enhancements & Technical Debt

### Potential Features
- [ ] Support for activity GPX export (not just routes)
- [ ] Batch download multiple routes
- [ ] Custom file naming patterns
- [ ] Direct integration with popular apps
- [ ] Offline route storage and management
- [ ] Export format options (TCX, FIT)

### Technical Improvements
- [ ] Add proper error analytics/logging
- [ ] Implement certificate pinning
- [ ] Add unit tests for OAuth flow
- [ ] Consider WorkManager for background downloads
- [ ] Improve URL parsing robustness

## Troubleshooting Common Issues

### Build Issues
```bash
# Gradle sync failed
./gradlew clean && ./gradlew build

# SDK/NDK issues
# Ensure Android SDK 34+ installed in Android Studio
# Update Gradle plugin if needed
```

### Runtime Issues
- **"Authentication cancelled or failed"**: Complete Strava login, check internet
- **"Invalid GPX file received"**: Route might be private, try different URL
- **"Network error"**: Check internet connection, validate Strava URL
- **"Error opening file"**: Install GPX-compatible app (Komoot, etc.)

### Configuration Issues
- **"Please set up your Strava API credentials first"**: Update `local.properties`
- **BuildConfig not found**: Enable `buildConfig true` in app/build.gradle
- **Token errors**: Disconnect and reconnect to Strava in app

## Summary for AI Assistants

When working on this codebase:

1. **Read SPECIFICATION.md first** to understand core project goals
2. **Check claude-notes/** for implementation context and lessons learned
3. **Update SPECIFICATION.md** when requirements change
4. **Update claude-notes/** for implementation details and discoveries
5. **Follow Android development patterns** documented in claude-notes/android-patterns.md
6. **Centralize configuration** using buildConfigField in build.gradle
7. **Test on real device** (Pixel 8 target) via USB debugging
8. **Never commit secrets** - use local.properties for credentials
9. **Maintain single OAuth app model** - one app, many users
10. **Keep documentation clean** - remove outdated information regularly
11. **Follow git branch naming** - `claude/[session-id]` pattern required
12. **Use exponential backoff** for network operations (git push/fetch)

This codebase follows experimental, fast-iteration development. Prioritize working functionality over perfect architecture. The app is "vibe-coded" and should be treated as such.
