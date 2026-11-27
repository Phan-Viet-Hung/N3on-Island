# N3onIsland

Android Kotlin + Jetpack Compose Dynamic Island / Flyme Live Capsule clone.

## Build & Run
```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell appops set com.n3on.island SYSTEM_ALERT_WINDOW allow
adb shell am start -n com.n3on.island/.MainActivity
```

## Quick Test (< 10s)
```bash
adb shell am startservice -n com.n3on.island/.IslandOverlayService --es cmd alert_test
```
