# TCL two-app build

From the repository root with JDK 17 and Android SDK 36, run

```sh
./gradlew -PtwoAppHome=true :app:assembleRelease :app:testDebugUnitTest :app:lintRelease
```

On Windows without a wrapper batch file, set ANDROID_HOME and run

```powershell
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain -PtwoAppHome=true :app:assembleRelease :app:testDebugUnitTest :app:lintRelease
```

The opt-in APK uses com.kevin.glasslauncher.duo. Keep the same signing key for upgrades.
Without keystore.properties the project uses the local Android debug key. Never publish this build.
Normal builds retain the original launcher and ID.

The fixed dock uses YouTube for Android TV and [TV Bro](https://github.com/truefedex/tv-bro/releases/tag/v3.2.0).
Use the WebView-only generic geckoExcluded build on this TV. If TV Bro is absent or disabled,
the dock falls back to TCL BrowseHere when available. Only one browser appears. Left and Right move focus.
OK opens the app. Hold OK for Quick Controls, or move up to the clock. An absent app has no tile.
The clock keeps settings accessible. Android Settings can still launch other apps. This is not kiosk mode.

The dock keeps the existing glass and focus effects. It skips the grid, top shelf, usage ranking,
launch history and per-app backdrop. Weather and wallpaper rotation default to off. Automatic
upstream APK updates are off because this build has a separate package name.

## Recover stock Home before removing Glass

On this TCL the stock Home has higher priority. Keep it installed. With an authorized ADB connection
to the intended TV, restore it before uninstalling or clearing the custom launcher.

```sh
adb shell pm enable --user 0 com.google.android.tvlauncher
adb shell cmd package set-home-activity --user 0 com.google.android.tvlauncher/.MainActivity
adb shell input keyevent HOME
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

Verify the stock home opens. App cleanup is independent of the APK. No package is removed by the launcher.

## Optional Porsche background

For the private TV build, put the 3840x2160 JPEG from the wallpaper credits at
`app/private-assets/wallpapers/911-studio.jpg` and add `-PstudioWallpaper=true`
to the two-app build command. Keep the image and resulting APK private. Android
decodes the photo at 1920x1080. The wallpaper picker lists it under Cars.
An explicitly saved selection takes precedence over the default.
