# Strava GPX Exporter Android App

## Project Overview
Create a simple Android application that allows users to download GPX files from Strava route URLs and open them in external apps like Komoot or weather forecasting applications. This addresses a missing feature in the official Strava Android app.

## Core Functionality
1. **URL Input**: Simple text field where users can paste Strava route URLs
2. **GPX Download**: Extract route data from Strava and convert to GPX format
3. **File Export**: Save GPX files locally and provide options to open in external apps
4. **Simple UI**: Clean, minimal interface focused on the core workflow

## Technical Requirements

### Android Specifications
- Target Android API 34+ (Android 14+)
- Minimum SDK 26 (Android 8.0) for broader compatibility, or SDK 29 (Android 10) if you want to be more modern
- Use Kotlin (preferred) or Java
- Material Design 3 components

### Key Features to Implement (Minimal Solution)
1. **Simple UI**: Text input field for Strava URL + download button
2. **URL Parsing**: Extract Strava route IDs from Strava URLs, including mobile app shared links (strava.app.link) and group event URLs
3. **Direct GPX Download**: Download GPX file directly from Strava (no conversion needed)
4. **File Handling**: Save file and immediately trigger "Open With..." dialog, OR save file and display clickable link/button to trigger the dialog
5. **Basic Error Handling**: Show simple error messages for common failures

### Strava Integration
- Download GPX files directly from Strava's export endpoints
- Handle public routes (may require minimal authentication or none for public routes)
- Focus on the direct file download approach rather than API data conversion

### Required Permissions
- Internet access for API calls
- Storage permissions for saving GPX files
- Consider using scoped storage for Android 10+

## User Flow (Updated with Authentication)
1. User opens app
2. If not authenticated: User taps "Connect to Strava" and completes OAuth flow
3. User pastes Strava route URL into text field
4. User taps "Download" button
5. App downloads GPX file from Strava using authenticated API calls
6. App either:
   - Automatically shows "Open With..." dialog, OR
   - Shows "File saved! Tap here to open" button that triggers the dialog
7. User selects Komoot/headunit app from the dialog

## Technical Implementation Notes

### Project Structure
- Create a standard Android Studio project with Single Activity
- Use modern Android architecture (ViewModel, LiveData if appropriate)
- Keep dependencies minimal but include essential libraries like OkHttp for networking

### API Considerations
- **REQUIRED**: Strava OAuth authentication is mandatory for all GPX downloads (including public routes)
- Implement OAuth 2.0 flow with PKCE for mobile app security
- Store access tokens securely using Android's EncryptedSharedPreferences
- Handle token refresh automatically when tokens expire
- Require users to register their own Strava API application and provide client credentials
- Support both personal and private routes through authenticated requests

### GPX Format
- Ensure generated GPX files are valid and compatible with popular apps
- Include essential elements: route name, description, track points with lat/lon
- Consider including elevation data if available from Strava

### Error Handling
- Invalid URLs
- Network connectivity issues
- Download failures
- File writing permissions

## Additional Considerations
- Keep the UI extremely simple: just URL input + download button + status/result area
- Consider automatic "Open With..." dialog vs. manual click - whichever provides better UX
- Include basic setup instructions for any required authentication
- Focus on making the file handoff to external apps as seamless as possible
- Research Strava's direct GPX export URL patterns

## Success Criteria
The app should successfully:
1. Accept Strava route URLs in a simple text field
2. Download GPX files directly from Strava
3. Either automatically trigger "Open With..." dialog or provide easy one-click access to it
4. Allow users to seamlessly open files in Komoot, headunit software, or other compatible apps
5. Handle basic errors (invalid URLs, network issues) with simple error messages

Please create the complete Android project structure, implement all core functionality, and provide clear documentation for setup and usage and how I deploy this to my Android Pixel 8 phone.
