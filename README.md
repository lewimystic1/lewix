# Orbit Home

A small, ad-free Android home launcher. Your apps float on a rotating 3D sphere.
Drag to spin it, tap an icon to open the app. Your own wallpaper shows behind it.

- No internet permission, so no ads and no tracking are possible.
- Tick the ⚙ button to choose which apps are on the sphere (20–30 runs best on 2 GB phones).
- "Search apps…" at the bottom finds any app, including ones not on the sphere.
- Works on Android 7+ (built for Android 12 Go phones).

## Get the APK (no Android Studio needed)

1. Make a free account on github.com and create a new **empty** repository (private is fine).
2. Upload everything in this folder to it (Add file → Upload files, drag the folder contents in).
   Make sure the hidden folder `.github` goes up too. If it doesn't, use
   Add file → Create new file, type `.github/workflows/build.yml` as the name, and paste in that file's text.
3. Open the **Actions** tab. The "Build APK" job starts by itself (about 3–5 minutes).
4. When it shows a green tick, open it and download **OrbitHome-apk** at the bottom. Unzip it to get `app-debug.apk`.
5. Send the APK to your phone and install it (allow "install unknown apps" for the app you open it from).
6. Press Home → choose **Orbit Home** → **Always**.

To go back to your old launcher: Settings → Apps → Default apps → Home app.

## Making it permanent (default home app)

Orbit Home shows a blue banner at the top until Android confirms it is your default home app.
Tap the banner and choose **Orbit Home → Always / Set as default**. If nothing happens (some Xiaomi/Redmi
and Infinix phones hide the popup), set it by hand:

- Redmi / Xiaomi: Settings → Home screen → Default launcher → Orbit Home
- Infinix / others: Settings → Apps → Default apps → Home app → Orbit Home

Use the ⚙ button to change the sphere size with the slider.

## Updating from an older build

The first APK I gave you was signed with a random key, so install this one after **uninstalling** the old Orbit Home
(you will just have to tick your apps again). Builds from now on use a fixed key and install over each other.

## If the build shows a red cross

Open the failed job, copy the last red error lines and send them to Claude.

## Files

- `app/src/main/assets/index.html` – the sphere and all screens (HTML + JavaScript)
- `app/src/main/java/app/orbithome/MainActivity.kt` – the launcher glue (app list, opening apps)
- `app/src/main/AndroidManifest.xml` – the HOME declaration that makes it a launcher
