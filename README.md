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

## Publish with Vercel

The project is configured for Vercel builds and React Router deep links. No custom CI/CD setup is needed.

1. Import the existing GitHub repository (`Gmanoori/Stride_Prototype`) in the [Vercel dashboard](https://vercel.com/new).
2. Keep the detected Vite settings: build command `npm run build`, output directory `dist`.
3. If using Supabase, add `VITE_SUPABASE_URL` and `VITE_SUPABASE_PUBLISHABLE_KEY` in the Vercel project's environment variables, then redeploy.
4. Deploy. Vercel will provide a public URL you can open on your phone.

Once the GitHub repository is connected, Vercel automatically builds and deploys new commits. Alternatively, you can deploy manually from this folder with `npx vercel` and promote a deployment with `npx vercel --prod`.

Only use the Supabase publishable/anon key in browser environment variables; never add a service-role key. This prototype collects personal details, so use test data until authentication and production data protections are in place.

## Supabase Setup

Copy Supabase project values into a `.env.local` file:

```dotenv
VITE_SUPABASE_URL=https://your-project.supabase.co
VITE_SUPABASE_PUBLISHABLE_KEY=your-publishable-key
```

Apply the SQL migration from `drizzle/migrations/0000_create_stride_v2_tables.sql` in the Supabase SQL editor.

## Content

- Event Markdown: `content/events/`
- Club Markdown: `content/clubs/`
- Pincode coordinates: `content/pincodes.md`
- Placeholder image paths: `public/images/`
