# Local Testing Setup for Strava GPX Exporter

## Option 1: Android Studio (Recommended)

### Install Android Studio
```bash
# Download Android Studio from https://developer.android.com/studio
# Or install via snap:
sudo snap install android-studio --classic

# Or via flatpak:
flatpak install flathub com.google.AndroidStudio
```

### Set Up Emulator
1. **Open Android Studio**
2. **Open your project** - Select "Open an existing project" and choose this directory
3. **Install SDK Components** (if prompted):
   - Android SDK Platform-Tools
   - Android SDK Build-Tools
   - Android API 34 (or latest)
   - Android Emulator

4. **Create Virtual Device**:
   - Tools → AVD Manager → Create Virtual Device
   - Choose **Pixel 8** (to match your physical device)
   - Select **API 34** (Android 14) system image
   - Click **Download** if needed, then **Next** → **Finish**

5. **Run the App**:
   - Click the green **▶ Run** button
   - Select your virtual device
   - Wait for emulator to boot and app to install

## Option 2: Command Line Only (Minimal Setup)

### Install Android Command Line Tools
```bash
# Create Android SDK directory
mkdir -p ~/Android/Sdk

# Download command line tools
wget https://dl.google.com/android/repository/commandlinetools-linux-9477386_latest.zip
unzip commandlinetools-linux-9477386_latest.zip -d ~/Android/Sdk/

# Set environment variables
echo 'export ANDROID_HOME=~/Android/Sdk' >> ~/.bashrc
echo 'export PATH=$PATH:$ANDROID_HOME/cmdline-tools/bin:$ANDROID_HOME/platform-tools' >> ~/.bashrc
source ~/.bashrc

# Install required SDK components
cd ~/Android/Sdk/cmdline-tools/bin
./sdkmanager --sdk_root=$ANDROID_HOME "platform-tools" "platforms;android-34" "build-tools;34.0.0" "emulator" "system-images;android-34;google_apis_playstore;x86_64"

# Create AVD
./avdmanager --sdk_root=$ANDROID_HOME create avd -n test_pixel8 -k "system-images;android-34;google_apis_playstore;x86_64" -d "pixel_8"
```

### Build and Test
```bash
cd /home/jelen/code/jelen/vibe-export-strava-gpx

# Build the app
./gradlew assembleDebug

# Start emulator
$ANDROID_HOME/emulator/emulator -avd test_pixel8 &

# Wait for emulator to boot, then install
$ANDROID_HOME/platform-tools/adb install app/build/outputs/apk/debug/app-debug.apk
```

## Option 3: Quick Docker Test (Build Only)

If you just want to verify the code compiles:

```bash
# Use Android build environment in Docker
docker run --rm -v "$(pwd)":/project -w /project cimg/android:2023.12 ./gradlew assembleDebug
```

## Testing the App

### Test URLs to Try
Once the app is running, test with these public Strava routes:

1. **Find a public route**: Go to strava.com, search for public routes
2. **Copy the URL**: Should look like `https://www.strava.com/routes/123456789`
3. **Paste in app**: Test the download functionality
4. **Check file creation**: Files save to emulator's Downloads or app-specific directory

### What to Test
- ✅ URL input validation
- ✅ Download progress indicator
- ✅ GPX file creation
- ✅ "Open with" dialog functionality
- ✅ Error handling for invalid URLs
- ✅ Network connectivity

### Troubleshooting

**Gradle build fails:**
```bash
./gradlew clean
./gradlew assembleDebug --stacktrace
```

**Emulator won't start:**
```bash
# Check available AVDs
$ANDROID_HOME/emulator/emulator -list-avds

# Start with more memory
$ANDROID_HOME/emulator/emulator -avd test_pixel8 -memory 4096
```

**App crashes on download:**
- Check emulator has internet connection
- Try different Strava URLs (some routes may be private)
- Check Android Studio logcat for error details

## Next Steps After Local Testing

Once you've verified the app works in the emulator:
1. Test with various Strava URLs
2. Check GPX file content is valid
3. Test "Open with" functionality
4. Ready to deploy to your physical Pixel 8!

The emulator environment closely matches your real device, so successful testing here means it should work well on your Pixel 8.