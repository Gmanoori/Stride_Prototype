import { useEffect, useMemo, useState } from 'react'
import { Check, Share2, Sparkles } from 'lucide-react'
import { ageFromDob } from '../lib/format'
import { runnerToken } from '../lib/token'
import type { Passport } from '../lib/types'
import { cloud } from '../lib/cloud-client'

type Props = { open: boolean; existing?: Passport | null; onSave: (passport: Passport) => void }

export default function OnboardingModal({ open, existing, onSave }: Props) {
  const [form, setForm] = useState<Passport>(() => existing || {
    runner_token: runnerToken(),
    full_name: '',
    dob: '',
    email: '',
    whatsapp: '',
    familiarity: 'Never run',
    distance_goal: '5 km',
    looking_for: [],
    pincode: '560001',
    radius_km: 5,
    active_days: [],
    active_slots: [],
    referrals: [],
    invite_code: `STR-${runnerToken().slice(0, 6).toUpperCase()}`,
  })
  const [friend, setFriend] = useState('')
  const age = useMemo(() => ageFromDob(form.dob), [form.dob])

  useEffect(() => {
    if (existing) setForm(existing)
  }, [existing])

  if (!open) return null
  const set = (key: keyof Passport, value: unknown) => setForm((current) => ({ ...current, [key]: value }))
  const toggle = (key: 'looking_for' | 'active_days' | 'active_slots', value: string) =>
    setForm((current) => ({ ...current, [key]: (current[key] as string[]).includes(value)
      ? (current[key] as string[]).filter((item) => item !== value)
      : [...(current[key] as string[]), value] }))
  const submit = async (event: React.FormEvent) => {
    event.preventDefault()
    const saved = { ...form, runner_token: runnerToken(), created_at: form.created_at || new Date().toISOString() }
    localStorage.setItem('stride-passport-v2', JSON.stringify(saved))
    if (cloud) await cloud.from('passports').upsert(saved, { onConflict: 'runner_token' })
    onSave(saved)
  }

  return (
    <div className="modal-backdrop">
      <form className="onboarding" onSubmit={submit}>
        <div className="onboarding-head">
          <div className="brand-mark">S</div>
          <div><p>Welcome to</p><h2>Stride</h2></div>
          <Sparkles className="head-spark" size={22} />
        </div>
        <div className="form-progress"><span /><span /><span /><span /></div>
        <h3>Tell us about your running self</h3>
        <p className="form-subtitle">This helps us find runs that feel right for you.</p>
        <div className="form-grid">
          <label>Full name<input required value={form.full_name} onChange={(e) => set('full_name', e.target.value)} placeholder="Your name" /></label>
          <label>Date of birth<div className="dob-row"><input required type="date" value={form.dob} onChange={(e) => set('dob', e.target.value)} />{age !== null && <span className="age-badge">{age} yrs</span>}</div></label>
          <label>Email<input required type="email" value={form.email} onChange={(e) => set('email', e.target.value)} placeholder="you@example.com" /></label>
          <label>WhatsApp number<input required value={form.whatsapp} onChange={(e) => set('whatsapp', e.target.value)} placeholder="+91 98765 43210" /></label>
          <label>Running familiarity<select value={form.familiarity} onChange={(e) => set('familiarity', e.target.value)}><option>Never run</option><option>Occasional / C25K</option><option>Regular 5k/10k</option><option>Marathoner</option></select></label>
          <label>Distance goal<select value={form.distance_goal} onChange={(e) => set('distance_goal', e.target.value)}><option>1-3 km</option><option>5 km</option><option>10 km</option><option>21 km+</option></select></label>
          <label>Pincode<input required pattern="[0-9]{6}" value={form.pincode} onChange={(e) => set('pincode', e.target.value)} /></label>
          <label>Search radius<select value={form.radius_km} onChange={(e) => set('radius_km', Number(e.target.value))}><option value="3">3 km</option><option value="5">5 km</option><option value="10">10 km</option><option value="20">20 km</option></select></label>
        </div>
        <fieldset><legend>What are you looking for?</legend><div className="chip-grid">{['Casual','Discipline','Meet people','Jamming','Food & Bites','Race prep'].map((item) => <button type="button" key={item} className={form.looking_for.includes(item) ? 'chip active' : 'chip'} onClick={() => toggle('looking_for', item)}>{form.looking_for.includes(item) && <Check size={13} />}{item}</button>)}</div></fieldset>
        <fieldset><legend>Active days</legend><div className="chip-grid">{['Mon','Tue','Wed','Thu','Fri','Sat','Sun'].map((item) => <button type="button" key={item} className={form.active_days.includes(item) ? 'chip round active' : 'chip round'} onClick={() => toggle('active_days', item)}>{item}</button>)}</div></fieldset>
        <fieldset><legend>Preferred times</legend><div className="chip-grid">{['Early Morning','Morning','Evening','Night'].map((item) => <button type="button" key={item} className={form.active_slots.includes(item) ? 'chip active' : 'chip'} onClick={() => toggle('active_slots', item)}>{item}</button>)}</div></fieldset>
        <div className="referral-row"><label>Refer friends<input value={friend} onChange={(e) => setFriend(e.target.value)} placeholder="Friend's name or WhatsApp" /><button type="button" onClick={() => { if (friend.trim()) { set('referrals', [...form.referrals, friend.trim()]); setFriend('') } }}><Share2 size={15} /> Add</button></label></div>
        <button className="primary-button onboarding-submit" type="submit">Find my runs</button>
      </form>
    </div>
  )
}
