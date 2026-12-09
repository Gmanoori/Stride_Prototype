# Stride v2 — Complete Copilot Agent Build Specification & Prompt

## Overview & Goal
Build **Stride**, a mobile-first community running discovery and booking web application prototype (v2).
This document contains the complete specification, database schemas, content models, business logic, route flows, UI styling tokens, and prompt instructions to reconstruct the application in VS Code with GitHub Copilot Agent.

---

## 1. System Architecture & File Tree

```text
├── content/
│   ├── clubs/
│   │   ├── couch-to-curb.md
│   │   ├── harbor-striders.md
│   │   └── summit-run-club.md
│   ├── events/
│   │   ├── hill-repeats.md
│   │   ├── inaugural-loop.md
│   │   └── sunrise-river.md
│   └── pincodes.md
├── public/
│   └── images/
│       ├── clubs/
│       └── events/
├── src/
│   ├── components/
│   │   ├── AppNav.tsx
│   │   ├── EventCard.tsx
│   │   ├── PhotoCarousel.tsx
│   │   └── OnboardingModal.tsx
│   ├── lib/
│   │   ├── cloud-client.ts
│   │   ├── content.ts
│   │   ├── format.ts
│   │   ├── run-apps.ts
│   │   ├── runner.ts
│   │   ├── stride.ts
│   │   ├── token.ts
│   │   └── utils.ts
│   ├── routes/
│   │   ├── __root.tsx
│   │   ├── index.tsx
│   │   ├── bookings.tsx
│   │   ├── track.tsx
│   │   └── profile.tsx
│   ├── router.tsx
│   ├── start.ts
│   └── styles.css
├── drizzle/
│   └── migrations/
│       └── 0000_create_stride_v2_tables.sql
├── package.json
└── tsconfig.json
```

---

## 2. Core Business Rules & Non-Negotiables

1. **Strictly User-Provided Location (No System GPS)**:
   - Never query navigator.geolocation or system-derived GPS coordinates.
   - Runners input their postal pincode and select a radius (e.g., 3km, 5km, 10km, 20km).
   - Distance calculation uses the Haversine formula against pre-mapped coordinates in `content/pincodes.md`.
2. **First-Run Guarantee (Cult-style Inaugural Run)**:
   - Events marked `inaugural: true` are tailor-made for first-time runners: run-walk pacing, buddy mentorship, group claps at start and finish, and a physical goodie bag.
   - Logging an inaugural run on the Track screen triggers a celebratory confetti dialog and permanently awards the "First Run" badge in the Runner Passport profile.
3. **Club Comparisons (Strengths Only)**:
   - Comparisons across 5 dimensions: Strength, Vibe, Cooldown, Chemistry, Ease of Access.
   - No negative ratings, reviews, or put-downs are permitted. The UI exclusively surfaces positive attributes and high scores.
4. **WhatsApp Booking Redirection**:
   - Tapping "Book Spot" records the booking record in the database and immediately opens the club's WhatsApp community group link in a new tab.
5. **Run App Deep-Linking**:
   - Buttons for Strava, Adidas Running, and Samsung Health attempt to trigger native OS schemes (`strava://`, `runtastic://`, `samsunghealth://`). If not handled within 900ms, fall back to their Google Play Store URLs.

---

## 3. Database Migration (PostgreSQL / Supabase)

Save as `drizzle/migrations/0000_create_stride_v2_tables.sql`:

```sql
-- 1. Passports (Runner Profile)
create table public.passports (
  id uuid primary key default gen_random_uuid(),
  runner_token text not null unique,
  full_name text not null,
  dob date not null,
  email text not null,
  whatsapp text not null,
  familiarity text not null,
  distance_goal text not null,
  looking_for jsonb not null default '[]'::jsonb,
  pincode text not null,
  radius_km integer not null default 5,
  active_days jsonb not null default '[]'::jsonb,
  active_slots jsonb not null default '[]'::jsonb,
  referrals jsonb not null default '[]'::jsonb,
  invite_code text,
  created_at timestamptz not null default now()
);

-- 2. Booked Runs
create table public.bookings (
  id uuid primary key default gen_random_uuid(),
  runner_token text not null,
  event_id text not null,
  created_at timestamptz not null default now(),
  unique (runner_token, event_id)
);

-- 3. Logged Runs
create table public.logged_runs (
  id uuid primary key default gen_random_uuid(),
  runner_token text not null,
  event_id text,
  club_id text,
  source text not null default 'manual',
  distance_km numeric not null,
  duration_seconds integer not null,
  run_date date not null default current_date,
  created_at timestamptz not null default now()
);

-- 4. Club Reviews (Positive strengths 1-5)
create table public.reviews (
  id uuid primary key default gen_random_uuid(),
  runner_token text not null,
  club_id text not null,
  event_id text,
  strength integer not null default 0,
  vibe integer not null default 0,
  cooldown integer not null default 0,
  chemistry integer not null default 0,
  access integer not null default 0,
  comment text not null default '',
  created_at timestamptz not null default now()
);

-- 5. Social Handle Shares Tracking
create table public.handle_shares (
  id uuid primary key default gen_random_uuid(),
  runner_token text not null,
  club_id text not null,
  channel text not null,
  created_at timestamptz not null default now()
);

-- Runner token extraction function
create or replace function public.runner_token()
returns text
language sql
stable
set search_path = public
as $$
  select coalesce(
    nullif(current_setting('request.headers', true), '')::json ->> 'x-runner-token',
    ''
  )
$$;

GRANT EXECUTE ON FUNCTION public.runner_token() TO anon, authenticated, service_role;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.passports TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.bookings TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.logged_runs TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.reviews TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.handle_shares TO anon, authenticated;
GRANT ALL ON ALL TABLES IN SCHEMA public TO service_role;

-- Row Level Security
ALTER TABLE public.passports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bookings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.logged_runs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.reviews ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.handle_shares ENABLE ROW LEVEL SECURITY;

create policy "runner reads own passport" on public.passports for select to anon, authenticated using (runner_token = (select public.runner_token()));
create policy "runner inserts own passport" on public.passports for insert to anon, authenticated with check (runner_token = (select public.runner_token()));
create policy "runner updates own passport" on public.passports for update to anon, authenticated using (runner_token = (select public.runner_token())) with check (runner_token = (select public.runner_token()));

create policy "runner reads own bookings" on public.bookings for select to anon, authenticated using (runner_token = (select public.runner_token()));
create policy "runner inserts own bookings" on public.bookings for insert to anon, authenticated with check (runner_token = (select public.runner_token()));
create policy "runner deletes own bookings" on public.bookings for delete to anon, authenticated using (runner_token = (select public.runner_token()));

create policy "runner reads own runs" on public.logged_runs for select to anon, authenticated using (runner_token = (select public.runner_token()));
create policy "runner inserts own runs" on public.logged_runs for insert to anon, authenticated with check (runner_token = (select public.runner_token()));

create policy "runner reads own reviews" on public.reviews for select to anon, authenticated using (runner_token = (select public.runner_token()));
create policy "runner inserts own reviews" on public.reviews for insert to anon, authenticated with check (runner_token = (select public.runner_token()));

create policy "runner reads own shares" on public.handle_shares for select to anon, authenticated using (runner_token = (select public.runner_token()));
create policy "runner inserts own shares" on public.handle_shares for insert to anon, authenticated with check (runner_token = (select public.runner_token()));

-- Public Club Aggregates RPC
create or replace function public.club_stats(p_club_id text)
returns table (
  strength numeric,
  vibe numeric,
  cooldown numeric,
  chemistry numeric,
  access numeric,
  review_count bigint,
  share_count bigint
)
language sql
stable
security definer
set search_path = public
as $$
  select
    coalesce(avg(r.strength) filter (where r.strength > 0), 0),
    coalesce(avg(r.vibe) filter (where r.vibe > 0), 0),
    coalesce(avg(r.cooldown) filter (where r.cooldown > 0), 0),
    coalesce(avg(r.chemistry) filter (where r.chemistry > 0), 0),
    coalesce(avg(r.access) filter (where r.access > 0), 0),
    count(r.id),
    (select count(*) from public.handle_shares s where s.club_id = p_club_id)
  from public.reviews r
  where r.club_id = p_club_id
$$;

GRANT EXECUTE ON FUNCTION public.club_stats(text) TO anon, authenticated, service_role;
```

---

## 4. Markdown Content Files

### `content/pincodes.md`
```yaml
---
560001: 12.9716, 77.5946
560002: 12.9611, 77.5981
560025: 12.9352, 77.6145
560034: 12.9565, 77.6006
560038: 12.9308, 77.6101
560068: 13.0209, 77.5912
560076: 13.0102, 77.5505
560080: 13.0290, 77.6471
---

Pincode lookup table for calculating distances using Haversine formula.
```

### `content/events/inaugural-loop.md`
```yaml
---
id: inaugural-loop
title: Inaugural Loop
club: couch-to-curb
date: 2026-12-13
time: 07:30
area: Cubbon Park Gate 4
pincode: "560001"
distance_km: 3
pace: 8:30
level: Easy
surface: Road
spots: 25
popular: true
inaugural: true
post_run: Goodie bag + group photo at the bandstand
whatsapp: https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER
images:
  - /images/events/inaugural-loop-1.jpg
  - /images/events/inaugural-loop-2.jpg
  - /images/events/inaugural-loop-3.jpg
---

Your first run with Stride. New runners only, run-walk the whole way, and the group claps for you at the start line and again at the finish. Every runner who shows up leaves with a goodie bag, and the run earns your First Run badge in the app.
```

### `content/events/sunrise-river.md`
```yaml
---
id: sunrise-river
title: Sunrise River Stride
club: harbor-striders
date: 2026-12-12
time: 06:15
area: Sankey Tank Promenade
pincode: "560080"
distance_km: 8
pace: 6:00
level: Intermediate
surface: Paved trail
spots: 18
popular: true
inaugural: false
post_run: Filter coffee & warm dosas at the corner outlet
whatsapp: https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER
images:
  - /images/events/sunrise-river-1.jpg
  - /images/events/sunrise-river-2.jpg
  - /images/events/sunrise-river-3.jpg
---

A quiet morning loop along the water as the mist lifts. Even cadence, conversational tempo, and a guaranteed coffee spot reserved for the pack after cool-down.
```

### `content/events/hill-repeats.md`
```yaml
---
id: hill-repeats
title: Hill Repeats & Core
club: summit-run-club
date: 2026-12-15
time: 06:45
area: Nandi Foothills Trailhead
pincode: "560068"
distance_km: 6
pace: 5:45
level: Hard
surface: Trail / Incline
spots: 12
popular: false
inaugural: false
post_run: High-protein shakes & foam rolling on the grass
whatsapp: https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER
images:
  - /images/events/hill-repeats-1.jpg
  - /images/events/hill-repeats-2.jpg
  - /images/events/hill-repeats-3.jpg
---

Short, focused hill surges to build power and tendon strength. Coaches set three gradient groups so you can push your own threshold without anyone getting dropped.
```

### `content/clubs/couch-to-curb.md`
```yaml
---
id: couch-to-curb
name: Couch to Curb
tagline: New runners, zero pressure
handles:
  instagram: couchtocurb.runs
  strava: couch-to-curb
  whatsapp: https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER
strength: 3.2
vibe: 4.8
cooldown: 4.6
chemistry: 4.7
access: 4.5
highlights:
  - Run-walk intervals from day one, no one gets dropped
  - A dedicated mentor for every first-time runner
  - Gate 4 start, two minutes from the metro
images:
  - /images/clubs/couch-to-curb-1.jpg
  - /images/clubs/couch-to-curb-2.jpg
---

The club for people who have never run with a group before. Every session ends with a clap for the newest runner.
```

### `content/clubs/harbor-striders.md`
```yaml
---
id: harbor-striders
name: Harbor Striders
tagline: Crisp mornings, conversational paces
handles:
  instagram: harborstriders
  strava: harbor-striders
  whatsapp: https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER
strength: 4.2
vibe: 4.7
cooldown: 4.9
chemistry: 4.6
access: 4.1
highlights:
  - Scenic waterfront and lake loops every weekend
  - Always wraps up with warm breakfast & filter coffee
  - Three pace groups so you never run alone
images:
  - /images/clubs/harbor-striders-1.jpg
  - /images/clubs/harbor-striders-2.jpg
---

Community-first distance runners who balance steady morning miles with the best breakfast stops in the city.
```

### `content/clubs/summit-run-club.md`
```yaml
---
id: summit-run-club
name: Summit Run Club
tagline: Elevation, endurance, camaraderie
handles:
  instagram: summitrunclub
  strava: summit-runners
  whatsapp: https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER
strength: 4.8
vibe: 4.5
cooldown: 4.3
chemistry: 4.9
access: 3.8
highlights:
  - Trail and hill surges that build true aerobic power
  - Group mobility, foam-rolling, and strength clinics
  - Structured training blocks for upcoming half & full marathons
images:
  - /images/clubs/summit-run-club-1.jpg
  - /images/clubs/summit-run-club-2.jpg
---

For runners looking to push their pace, climb hills, and build stamina together in a supportive pack.
```

---

## 5. Core Utility Libraries (`src/lib/`)

### `src/lib/token.ts`
Manages runner identity via a persistent UUID stored in browser `localStorage`:
```ts
const TOKEN_KEY = "stride-runner-token";

export function runnerToken(): string {
  if (typeof window === "undefined") return "server-render-token";
  let token = window.localStorage.getItem(TOKEN_KEY);
  if (!token) {
    token = crypto.randomUUID();
    window.localStorage.setItem(TOKEN_KEY, token);
  }
  return token;
}
```

### `src/lib/cloud-client.ts`
Configures Supabase client passing `x-runner-token` header:
```ts
import { createClient } from "@supabase/supabase-js";
import { runnerToken } from "./token";

const url = import.meta.env.VITE_SUPABASE_URL;
const key = import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY || import.meta.env.VITE_SUPABASE_ANON_KEY;

export const cloud = createClient(url, key, {
  global: {
    headers: {
      get "x-runner-token"() {
        return runnerToken();
      },
    },
  },
});
```

### `src/lib/format.ts`
Helper functions for formatting numbers, pace, time, and calculating age:
```ts
export function formatTime(totalSeconds: number): string {
  const s = Math.max(0, Math.floor(totalSeconds));
  const h = Math.floor(s / 3600);
  const m = Math.floor((s % 3600) / 60);
  const sec = s % 60;
  const mm = String(m).padStart(2, "0");
  const ss = String(sec).padStart(2, "0");
  return h > 0 ? `${h}:${mm}:${ss}` : `${mm}:${ss}`;
}

export function formatPace(seconds: number, km: number): string {
  if (km < 0.01) return "--:--";
  const p = seconds / km;
  return `${Math.floor(p / 60)}:${String(Math.floor(p % 60)).padStart(2, "0")}`;
}

export function ageFromDob(dob: string): number | null {
  const d = new Date(`${dob}T00:00:00`);
  if (Number.isNaN(d.getTime())) return null;
  const now = new Date();
  let age = now.getFullYear() - d.getFullYear();
  const m = now.getMonth() - d.getMonth();
  if (m < 0 || (m === 0 && now.getDate() < d.getDate())) age -= 1;
  return age;
}
```

### `src/lib/run-apps.ts`
External run app deep link launcher:
```ts
export type RunApp = {
  id: string;
  name: string;
  scheme: string;
  playStore: string;
};

export const RUN_APPS: RunApp[] = [
  {
    id: "strava",
    name: "Strava",
    scheme: "strava://",
    playStore: "https://play.google.com/store/apps/details?id=com.strava",
  },
  {
    id: "adidas",
    name: "Adidas Running",
    scheme: "runtastic://",
    playStore: "https://play.google.com/store/apps/details?id=com.runtastic.android",
  },
  {
    id: "samsung",
    name: "Samsung Health",
    scheme: "samsunghealth://",
    playStore: "https://play.google.com/store/apps/details?id=com.sec.android.app.shealth",
  },
];

export function openRunApp(app: RunApp): void {
  const start = Date.now();
  window.location.href = app.scheme;
  setTimeout(() => {
    if (document.visibilityState === "visible" && Date.now() - start < 1500) {
      window.open(app.playStore, "_blank", "noopener,noreferrer");
    }
  }, 900);
}
```

---

## 6. Screen & Component Specifications

### 1. `OnboardingModal.tsx`
Checks if `localStorage.getItem("stride-passport-v2")` exists. If not, renders a modal or dedicated flow:
- Inputs:
  1. Full Name
  2. Date of Birth (shows calculated age badge)
  3. Email
  4. WhatsApp Phone
  5. Running Familiarity (`Never run`, `Occasional / C25K`, `Regular 5k/10k`, `Marathoner`)
  6. Distance Goal (`1-3 km`, `5 km`, `10 km`, `21 km+`)
  7. Looking for: Multi-select tags (`Casual`, `Discipline`, `Meet people`, `Jamming`, `Food & Bites`, `Race prep`)
  8. Pincode & Radius (3 km, 5 km, 10 km, 20 km)
  9. Active Hours: Days of week checkboxes + Time slots (Early Morning, Morning, Evening, Night)
  10. Refer friends: WhatsApp share link + typed friends list
- On submission: saves to `localStorage` and upserts to `public.passports` via Supabase.

### 2. `src/routes/index.tsx` (Home)
- **Top Bar**: Runner greeting, current pincode, radius badge, and toggle for "Club Comparison" mode.
- **Tab Filter**:
  - "Runs Near You" (filters events where distance to runner's pincode <= radius)
  - "Popular" (filters events where `popular === true`)
- **Event Card** (`src/components/EventCard.tsx`):
  - Image Carousel with dot navigation (`src/components/PhotoCarousel.tsx`).
  - Badges: `FIRST RUN WELCOME` (if inaugural), `POPULAR`, and `BOOKED`.
  - Date, time, area, distance (km), pace, and "After the run" social perk.
  - Short description.
  - "Book Spot" CTA: records row in `public.bookings` and redirects to WhatsApp group URL in a new window.
- **Club Comparison View**:
  - Renders when toggled.
  - Displays cards for all clubs showing 5 positive traits: Strength, Vibe, Cooldown, Chemistry, Access.
  - Calculates combined score from Markdown baseline + `public.club_stats` database RPC.
  - Share club handle buttons (Instagram, Strava, WhatsApp) that record to `public.handle_shares`.

### 3. `src/routes/bookings.tsx` (My Bookings)
- Shows all active bookings by comparing `public.bookings` with the event catalog.
- Displays event details, start time, meeting spot, and a "Join WhatsApp Community" action.
- Allows user to cancel booking with confirmation.

### 4. `src/routes/track.tsx` (Track & Log)
- **Header**: Tab to switch between "Manual Log" and "Connected Apps".
- **Connected Apps**: Big touch buttons for Strava, Adidas Running, Samsung Health using `openRunApp()`.
- **Manual Logger**:
  - Select event / club (optional).
  - Date picker, Distance in KM, Duration in minutes & seconds.
  - Auto-calculates pace (min/km).
  - Submit button records into `public.logged_runs`.
  - **Inaugural Celebration**: If runner had 0 logged runs and logs an inaugural run, trigger celebration modal with congratulations for their first run and unlock the "First Run" badge.

### 5. `src/routes/profile.tsx` (Runner Passport)
- **Passport Header**: Runner name, Age, Member since date, Familiarity level.
- **Badge Showcase**: First Run Badge (shows locked or unlocked state), Distance Explorer, etc.
- **My Schedule**: Days and preferred time slots.
- **Goals & Vibes**: Distance goal chips and "looking for" tags.
- **Referrals**: Shows unique invite code, WhatsApp share CTA, and list of entered friend referrals.
- **Location Settings**: Inline edit for Pincode and Radius.

### 6. `src/components/AppNav.tsx`
Bottom navigation bar on mobile (sticky, safe area inset padding) and clean header on desktop:
- Home (Compass / Calendar icon)
- Bookings (Ticket / Bookmark icon)
- Track (Activity / Play icon)
- Profile (User / Shield icon)

---

## 7. Copilot Execution Prompt

When working in VS Code with Copilot Agent, issue this prompt:

```text
Please build the Stride v2 application according to the specifications above:
1. Setup the project files, install dependencies (lucide-react, sonner, @supabase/supabase-js, canvas-confetti).
2. Create the Markdown files under /content/ for events, clubs, and pincodes.
3. Apply the database schema and RLS policies in Supabase.
4. Implement all library utilities in src/lib/.
5. Build all shared components: AppNav, EventCard, PhotoCarousel, and OnboardingModal.
6. Implement all routes: __root.tsx, index.tsx, bookings.tsx, track.tsx, and profile.tsx.
7. Ensure zero typescript or build errors, and verify the light-sky responsive layout on 360px and 768px viewports.
```
