# CatQueens

A cozy cat logic puzzle game built natively for **Android (Kotlin + Jetpack Compose)** and **iOS (Swift + SwiftUI)**.

## Project Structure

- `android/` — Native Android app written in Kotlin using Jetpack Compose, SoundPool/MediaPlayer audio, and SharedPreferences persistence.
- `ios/` — Native iOS app written in Swift using SwiftUI, AVFoundation audio, and UserDefaults persistence.

## Building & Testing

### Android (Kotlin)
```bash
cd android
./gradlew testDebugUnitTest assembleDebug
```

### iOS (Swift)
Open `ios/Runner.xcodeproj` in Xcode (iOS 15.0+), or run via `xcodebuild`:
```bash
xcodebuild test -project ios/Runner.xcodeproj -scheme Runner -destination 'platform=iOS Simulator,name=iPhone 15'
```
