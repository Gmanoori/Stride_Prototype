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

create table public.bookings (
  id uuid primary key default gen_random_uuid(),
  runner_token text not null,
  event_id text not null,
  created_at timestamptz not null default now(),
  unique (runner_token, event_id)
);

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

create table public.handle_shares (
  id uuid primary key default gen_random_uuid(),
  runner_token text not null,
  club_id text not null,
  channel text not null,
  created_at timestamptz not null default now()
);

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

grant execute on function public.runner_token() to anon, authenticated, service_role;
grant select, insert, update, delete on public.passports to anon, authenticated;
grant select, insert, update, delete on public.bookings to anon, authenticated;
grant select, insert, update, delete on public.logged_runs to anon, authenticated;
grant select, insert, update, delete on public.reviews to anon, authenticated;
grant select, insert, update, delete on public.handle_shares to anon, authenticated;
grant all on all tables in schema public to service_role;

alter table public.passports enable row level security;
alter table public.bookings enable row level security;
alter table public.logged_runs enable row level security;
alter table public.reviews enable row level security;
alter table public.handle_shares enable row level security;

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

create or replace function public.club_stats(p_club_id text)
returns table (strength numeric, vibe numeric, cooldown numeric, chemistry numeric, access numeric, review_count bigint, share_count bigint)
language sql stable security definer set search_path = public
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
grant execute on function public.club_stats(text) to anon, authenticated, service_role;
