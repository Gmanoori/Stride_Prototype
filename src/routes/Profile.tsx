import { useState } from 'react'
import { CalendarDays, MapPin, Share2, Settings } from 'lucide-react'
import type { Passport } from '../lib/types'
import { ageFromDob } from '../lib/format'
import { cloud } from '../lib/cloud-client'
import { openExternalUrl } from '../lib/external-links'
import { toast } from 'sonner'

export default function Profile({ passport, onEdit, onUpdate }: { passport: Passport; onEdit: () => void; onUpdate: (passport: Passport) => void }) {
  const [locationOpen, setLocationOpen] = useState(false)
  const [pincode, setPincode] = useState(passport.pincode)
  const [radius, setRadius] = useState(passport.radius_km)
  const runs = JSON.parse(localStorage.getItem('stride-runs-v2') || '[]') as unknown[]
  const saveLocation = async () => {
    const updated = { ...passport, pincode, radius_km: radius }
    localStorage.setItem('stride-passport-v2', JSON.stringify(updated))
    if (cloud) await cloud.from('passports').upsert(updated, { onConflict: 'runner_token' })
    onUpdate(updated)
    setLocationOpen(false)
  }
  const share = async () => {
    const url = `https://wa.me/?text=${encodeURIComponent(`Join me on Stride! Invite code: ${passport.invite_code}`)}`
    await openExternalUrl(url)
  }
  return (
    <main className="screen profile-screen"><header className="screen-header profile-header"><div><p className="eyebrow">Runner Passport</p><h1>{passport.full_name}</h1></div><button className="icon-button" type="button" onClick={onEdit} aria-label="Edit profile"><Settings size={20} /></button></header>
      <section className="passport-card"><div className="passport-avatar">{passport.full_name.charAt(0).toUpperCase()}</div><div><p>{passport.familiarity}</p><h2>{ageFromDob(passport.dob)} years old</h2><span>Member since {passport.created_at ? new Date(passport.created_at).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' }) : 'Today'}</span></div></section>
      <section className="profile-section"><div className="section-heading"><h2>Badges</h2></div><div className="badge-grid"><div className={runs.length ? 'badge-item unlocked' : 'badge-item'}><div className="badge-medal">{runs.length ? '1st' : '—'}</div><strong>First Run</strong><small>{runs.length ? 'Unlocked' : 'Locked'}</small></div><div className="badge-item"><div className="badge-medal">10K</div><strong>Distance Explorer</strong><small>Keep going</small></div></div></section>
      <section className="profile-section"><div className="section-heading"><h2>My Schedule</h2><CalendarDays size={18} /></div><div className="schedule-row"><div><span>Days</span><strong>{passport.active_days.join(', ') || 'Not set'}</strong></div><div><span>Preferred times</span><strong>{passport.active_slots.join(', ') || 'Not set'}</strong></div></div></section>
      <section className="profile-section"><div className="section-heading"><h2>Goals & Vibes</h2></div><div className="goal-row"><span>Goal</span><strong>{passport.distance_goal}</strong></div><div className="chip-grid profile-chips">{passport.looking_for.map((item) => <span className="chip" key={item}>{item}</span>)}</div></section>
      <section className="profile-section"><div className="section-heading"><h2>Referrals</h2></div><div className="invite-code"><div><span>Invite code</span><strong>{passport.invite_code}</strong></div><button type="button" onClick={() => void share().catch(() => toast.error('Could not open WhatsApp.'))}><Share2 size={16} /> WhatsApp</button></div>{passport.referrals.length > 0 && <p className="friends-list">Friends: {passport.referrals.join(', ')}</p>}</section>
      <section className="profile-section location-section"><div className="section-heading"><h2><MapPin size={18} /> Location</h2><button type="button" onClick={() => setLocationOpen((value) => !value)}>Edit</button></div>{locationOpen ? <div className="location-edit"><label>Pincode<input value={pincode} onChange={(e) => setPincode(e.target.value)} /></label><label>Radius<select value={radius} onChange={(e) => setRadius(Number(e.target.value))}><option value="3">3 km</option><option value="5">5 km</option><option value="10">10 km</option><option value="20">20 km</option></select></label><button className="primary-button" type="button" onClick={saveLocation}>Save location</button></div> : <p>{passport.pincode} · Within {passport.radius_km} km</p>}</section>
    </main>
  )
}
