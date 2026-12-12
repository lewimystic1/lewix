# Orbit Home

A small, ad-free Android home launcher. Your apps float on a rotating 3D sphere.
Drag to spin it, tap an icon to open the app. Your own wallpaper shows behind it.

- No internet permission, so no ads and no tracking are possible.
- Tick the ⚙ button to choose which apps are on the sphere (20–30 runs best on 2GB phones).
- "Search apps…" at the bottom finds any app, including ones not on the sphere.
- Works on Android 7+ (built for Android 12+ phones).

- `app/src/main/assets/index.html` – the sphere and all screens (HTML + JavaScript)
- `app/src/main/java/app/orbithome/MainActivity.kt` – the launcher glue (app list, opening apps)
- `app/src/main/AndroidManifest.xml` – the HOME declaration that makes it a launcher
