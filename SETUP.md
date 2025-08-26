# Setup Instructions for Strava GPX Exporter

## For App Developer (You)

If you're the developer distributing this app, you need to set up the Strava API credentials once:

### Step 1: Create Your Strava API Application

1. Go to [https://www.strava.com/settings/api](https://www.strava.com/settings/api)
2. Click "Create App" 
3. Fill in the application details:
   - **Application Name**: "Strava GPX Exporter" (or your preferred name)
   - **Category**: Choose "Data Importer" or "Utility"
   - **Club**: Leave blank
   - **Website**: Your GitHub repo or personal website
   - **Application Description**: "Android app to export GPX files from Strava routes"
   - **Authorization Callback Domain**: Enter: `com.example.stravagpxexporter`

4. Click "Create" to create your application
5. Note down the **Client ID** from the created application

### Step 2: Configure the App for Distribution

1. Open the Android Studio project
2. Navigate to: `app/build.gradle`
3. Find this line around line 21:
   ```gradle
   buildConfigField "String", "STRAVA_CLIENT_ID", '"YOUR_STRAVA_CLIENT_ID"'
   ```
4. Replace `YOUR_STRAVA_CLIENT_ID` with the actual Client ID from Step 1

Example:
```gradle
buildConfigField "String", "STRAVA_CLIENT_ID", '"12345"'
```

**Note:** Keep the double quotes around your Client ID in the gradle file.

**Security Notes:**
- The Client ID is not secret and can be embedded in the app
- You do NOT need the Client Secret (we use PKCE for security)
- Each user will authorize your single app, not create their own

### Step 3: Build and Distribute

1. Build the APK/AAB in Android Studio
2. Distribute to users (Google Play, direct APK, etc.)

## For App Users (Your Friends)

Users just need to:

### Step 1: Install and Use

1. Install the app on your Android device
2. Open the app and tap "Connect to Strava"
3. You'll be taken to Strava's website in your browser
4. Log in to Strava and authorize the app
5. Return to the app - you should see "✓ Connected to Strava"

### Step 2: Download GPX Files

1. Go to any Strava route page (e.g., `https://www.strava.com/routes/123456789`)
2. Copy the URL
3. Paste it into the app
4. Tap "Download GPX"
5. Once downloaded, tap "Open GPX File" to open it in Komoot or another app

## Troubleshooting

### "Please set up your Strava API credentials first"
- You haven't replaced `YOUR_STRAVA_CLIENT_ID` in the code
- Make sure to rebuild the app after making changes

### "Authentication cancelled or failed"
- Check that your redirect URI in Strava settings is exactly: `com.example.stravagpxexporter`
- Make sure your Strava app is approved (it should be instant for personal use)

### "Route not found" or "Forbidden"
- The route might be private and you don't have access
- Try with a public route first
- Make sure the URL is a valid Strava route URL

### "Unauthorized" or token errors
- Try disconnecting and reconnecting to Strava in the app
- Check if your Strava API application is still active

## Privacy and Security

- Your Strava credentials are stored securely on your device
- This app only requests minimal permissions: read access to your activities and routes
- No data is sent to external servers besides Strava's official API
- You can revoke access anytime in your Strava account settings

## Rate Limits

Strava has rate limits on their API:
- 15-minute rate limit: 100 requests
- Daily rate limit: 1,000 requests

For normal personal use, you shouldn't hit these limits.