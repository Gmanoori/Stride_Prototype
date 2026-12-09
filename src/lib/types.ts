export type Passport = {
  runner_token: string
  full_name: string
  dob: string
  email: string
  whatsapp: string
  familiarity: string
  distance_goal: string
  looking_for: string[]
  pincode: string
  radius_km: number
  active_days: string[]
  active_slots: string[]
  referrals: string[]
  invite_code?: string
  created_at?: string
}

export type EventItem = {
  id: string
  title: string
  club: string
  date: string
  time: string
  area: string
  pincode: string
  distance_km: number
  pace: string
  level: string
  surface: string
  spots: number
  popular: boolean
  inaugural: boolean
  post_run: string
  whatsapp: string
  images: string[]
  description: string
}

export type ClubItem = {
  id: string
  name: string
  tagline: string
  handles: { instagram: string; strava: string; whatsapp: string }
  strength: number
  vibe: number
  cooldown: number
  chemistry: number
  access: number
  highlights: string[]
  images: string[]
  description: string
}
