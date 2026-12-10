# Stride

Stride is a mobile-first community running discovery and booking prototype.

## Screenshots

All screenshots use the same 16:9 landscape framing.

### Onboarding

First-run runner passport collection.

![Onboarding](docs/screenshots/01-onboarding.png)

### Home

Nearby runs, popular runs, event details, photo carousels, and booking actions.

![Home](docs/screenshots/02-home.png)

### Club Comparison

Positive-strength comparison across running clubs.

![Club Comparison](docs/screenshots/03-club-comparison.png)

### Bookings

Booked runs and community join/cancellation actions.

![Bookings](docs/screenshots/04-bookings.png)

### Track - Manual Log

Log a run manually by event, club, date, distance, and duration.

![Manual run logging](docs/screenshots/05-track-manual.png)

### Track - Connected Apps

Launch supported running apps from the device.

![Connected running apps](docs/screenshots/06-track-apps.png)

### Runner Passport

Profile, badges, schedule, goals, referrals, and location settings.

![Runner Passport](docs/screenshots/07-passport.png)

## Run Locally

```powershell
npm install
npm run dev -- --host 127.0.0.1 --port 5174
```

Open `http://127.0.0.1:5174`.

## Build Native Apps

Stride uses Capacitor to package the existing React UI as installable Android and iOS apps.

1. Set up Supabase values in `.env.local` before building if cloud features are needed.
2. Build the web assets and sync them into the native projects:

   ```powershell
   npm run cap:sync
   ```

3. For Android, install Android Studio with the Android SDK, then open the project:

   ```powershell
   npm run cap:open:android
   ```

   Android Studio can run the app on an emulator or connected device and create signed release builds. A debug APK can also be built from PowerShell with:

   ```powershell
   .\android\gradlew.bat assembleDebug
   ```

   The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

4. For iOS, use a Mac with Xcode:

   ```sh
   npm run cap:open:ios
   ```

   iOS builds and App Store submission require Xcode and CocoaPods on macOS.

The Capacitor application ID is `com.runclubv1.stride` in `capacitor.config.json`. Choose a permanent, owned identifier before publishing to stores. Store releases also need signing credentials, store accounts, and final app icons/metadata. A CI/CD pipeline is optional; local builds are enough to get started.

## Optional Web Preview with Vercel

Vercel hosts the browser version only; it does not produce native Android or iOS apps. The project is configured for Vite builds and React Router deep links.

1. Import the existing GitHub repository (`Gmanoori/Stride_Prototype`) in the [Vercel dashboard](https://vercel.com/new).
2. Keep the detected Vite settings: build command `npm run build`, output directory `dist`.
3. If using Supabase, add `VITE_SUPABASE_URL` and `VITE_SUPABASE_PUBLISHABLE_KEY` in the Vercel project's environment variables, then redeploy.
4. Deploy to get a browser URL.

When GitHub is connected, Vercel automatically deploys new commits. This is optional and separate from building the native apps.

Only use the Supabase publishable/anon key in client builds; never add a service-role key. This prototype collects personal details, so use test data until authentication and production data protections are in place.

## Supabase Setup

Copy Supabase project values into a `.env.local` file:

```dotenv
VITE_SUPABASE_URL=https://your-project.supabase.co
VITE_SUPABASE_PUBLISHABLE_KEY=your-publishable-key
```

Apply the SQL migration from `drizzle/migrations/0000_create_stride_v2_tables.sql` in the Supabase SQL editor.

For native builds, the `.env.local` values are included in the bundled client assets at build time. Vercel's environment variables only affect Vercel builds.

## Content

- Event Markdown: `content/events/`
- Club Markdown: `content/clubs/`
- Pincode coordinates: `content/pincodes.md`
- Placeholder image paths: `public/images/`
