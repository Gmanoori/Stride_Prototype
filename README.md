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
