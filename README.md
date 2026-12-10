# Stride

Stride is a native Android running-community app built with Kotlin and Jetpack Compose. This branch contains the Android app; the React/Vite and Capacitor scaffolding has been removed from this branch. The app also shows a short animated Stride mark during startup.

## Screenshots

These landscape screenshots document the original prototype. They are retained as visual references and are not included in the APK.

### Onboarding

Runner passport collection.

![Onboarding](docs/screenshots/01-onboarding.png)

### Home

Nearby and popular runs, event details, and booking actions.

![Home](docs/screenshots/02-home.png)

### Club Comparison

Positive-strength comparison across running clubs.

![Club Comparison](docs/screenshots/03-club-comparison.png)

### Bookings

Booked runs and community join/cancellation actions.

![Bookings](docs/screenshots/04-bookings.png)

### Track - Manual Log

Manual run logging and history.

![Manual run logging](docs/screenshots/05-track-manual.png)

### Track - Connected Apps

Launch supported running apps.

![Connected running apps](docs/screenshots/06-track-apps.png)

### Runner Passport

Profile, badges, preferences, referrals, and location settings.

![Runner Passport](docs/screenshots/07-passport.png)

## Build a Debug APK

1. Install Android Studio with Android SDK Platform 35 and a Java 17 JDK.
2. Open the `android` folder in Android Studio and sync the project, or build from PowerShell at the repository root:

   ```powershell
   $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
   .\android\gradlew.bat -p .\android assembleDebug
   ```

   If your SDK is installed elsewhere, set `ANDROID_HOME` to that SDK directory.

3. Find the APK at `android/app/build/outputs/apk/debug/app-debug.apk`. Install it on an Android device or emulator to try the app.

The application ID is `com.runclubv1.stride`. A CI/CD pipeline is optional; a local Gradle build is enough to create a debug APK. Creating a Play Store release additionally requires signing configuration and store metadata.

## Supabase (Optional)

Without Supabase configuration, the app keeps the passport, bookings, and run history on the device. To enable cloud sync, set these properties in the ignored `android/local.properties` file:

```properties
stride.supabase.url=https://your-project.supabase.co
stride.supabase.publishableKey=your-publishable-key
```

Alternatively, Gradle reads `VITE_SUPABASE_URL` and `VITE_SUPABASE_PUBLISHABLE_KEY` from the process environment. Apply `drizzle/migrations/0000_create_stride_v2_tables.sql` in the Supabase SQL editor. Only use the publishable/anon key in a client app; never put a service-role key in the APK.

## Markdown Content and Reference Material

- `content/events/` and `content/clubs/` are the source for event and club data. Their YAML front matter supplies typed fields and `sort_order`; the Markdown body supplies each description. `content/pincodes.md` supplies the coordinates used for distance calculations.
- Gradle runs `generateCatalogFromMarkdown` during the Android build and generates typed Kotlin data under `android/app/build/`. Compose screens keep their layout in Kotlin and read the generated data through `android/app/src/main/java/com/runclubv1/stride/Catalog.kt`. Edit the Markdown files; generated files are build outputs and should not be edited.
- The image paths in the Markdown are references from the original prototype. The Android app currently uses native color placeholders because those image assets are not included.
- `docs/markdown/stride-v2-copilot-build-prompt.md` and `Ideas.md` preserve the original product requirements and planning notes; neither is needed to build the APK.
- `docs/screenshots/` contains the original prototype screenshots linked above.
- `drizzle/migrations/` contains the Supabase schema used when configuring optional cloud sync.
