# Android Build Patterns

## BuildConfig Pattern
- Modern AGP disables BuildConfig by default
- Must explicitly enable when using `buildConfigField`
- Principle: AGP optimizes for smaller APK sizes by default

## Gradle Wrapper Reliability
- Android Studio sync is most reliable for missing gradle-wrapper.jar
- Principle: IDE tooling handles Android build complexities better than manual fixes

## Resource File Validation
- Android XML resources require valid XML syntax, not HTML encoding
- Principle: Android toolchain is strict about XML correctness

## Java Version Dependencies
- Modern AGP requires Java 17+
- Android Studio bundles its own runtime to avoid version conflicts
- Principle: Use IDE for builds when CLI has version mismatches