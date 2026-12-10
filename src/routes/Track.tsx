import { useMemo, useState } from 'react'
import confetti from 'canvas-confetti'
import { Activity, Check, Smartphone } from 'lucide-react'
import { getClubs, getEvents } from '../lib/content'
import { formatPace } from '../lib/format'
import { openRunApp, RUN_APPS } from '../lib/run-apps'
import { cloud } from '../lib/cloud-client'
import { runnerToken } from '../lib/token'
import { toast } from 'sonner'

export default function Track() {
  const [tab, setTab] = useState<'manual' | 'apps'>('manual')
  const [eventId, setEventId] = useState('')
  const [clubId, setClubId] = useState('')
  const [date, setDate] = useState(new Date().toISOString().slice(0, 10))
  const [distance, setDistance] = useState('')
  const [minutes, setMinutes] = useState('')
  const [seconds, setSeconds] = useState('')
  const [celebrate, setCelebrate] = useState(false)
  const [saved, setSaved] = useState(false)
  const events = getEvents()
  const clubs = getClubs()
  const pace = useMemo(() => formatPace((Number(minutes) || 0) * 60 + (Number(seconds) || 0), Number(distance) || 0), [minutes, seconds, distance])

  const logRun = async (e: React.FormEvent) => {
    e.preventDefault()
    const km = Number(distance)
    const duration = (Number(minutes) || 0) * 60 + (Number(seconds) || 0)
    if (km <= 0 || duration <= 0) return
    const existing = JSON.parse(localStorage.getItem('stride-runs-v2') || '[]') as unknown[]
    const inaugural = eventId ? events.find((event) => event.id === eventId)?.inaugural : false
    const row = { runner_token: runnerToken(), event_id: eventId || null, club_id: clubId || null, source: 'manual', distance_km: km, duration_seconds: duration, run_date: date }
    localStorage.setItem('stride-runs-v2', JSON.stringify([...existing, row]))
    if (cloud) await cloud.from('logged_runs').insert(row)
    setSaved(true)
    if (inaugural && existing.length === 0) {
      setCelebrate(true)
      confetti({ particleCount: 160, spread: 80, origin: { y: 0.65 } })
    }
  }
  return (
    <main className="screen"><header className="screen-header"><div><p className="eyebrow">Keep moving</p><h1>Track & Log</h1></div></header>
      <div className="run-tabs"><button type="button" className={tab === 'manual' ? 'active' : ''} onClick={() => setTab('manual')}>Manual Log</button><button type="button" className={tab === 'apps' ? 'active' : ''} onClick={() => setTab('apps')}>Connected Apps</button></div>
      {tab === 'manual' ? <form className="manual-log" onSubmit={logRun}>
        <div className="form-grid"><label>Event (optional)<select value={eventId} onChange={(e) => setEventId(e.target.value)}><option value="">Just a run</option>{events.map((event) => <option key={event.id} value={event.id}>{event.title}</option>)}</select></label><label>Club (optional)<select value={clubId} onChange={(e) => setClubId(e.target.value)}><option value="">Not associated</option>{clubs.map((club) => <option key={club.id} value={club.id}>{club.name}</option>)}</select></label><label>Date<input type="date" value={date} onChange={(e) => setDate(e.target.value)} /></label><label>Distance in KM<input type="number" min="0.01" step="0.01" required value={distance} onChange={(e) => setDistance(e.target.value)} placeholder="5.0" /></label><label>Duration · Minutes<input type="number" min="0" value={minutes} onChange={(e) => setMinutes(e.target.value)} placeholder="30" /></label><label>Duration · Seconds<input type="number" min="0" max="59" value={seconds} onChange={(e) => setSeconds(e.target.value)} placeholder="00" /></label></div>
        <div className="pace-preview"><Activity size={20} /><div><span>Calculated pace</span><strong>{pace} /km</strong></div></div>
        <button className="primary-button" type="submit">{saved ? <><Check size={17} /> Logged successfully</> : 'Save run'}</button>
      </form> : <div className="apps-grid">{RUN_APPS.map((app) => <button type="button" key={app.id} onClick={() => void openRunApp(app).catch(() => toast.error(`Could not open ${app.name} or its app store.`))}><span className={`app-icon ${app.id}`}><Smartphone size={24} /></span><strong>{app.name}</strong><small>Open app</small></button>)}</div>}
      {celebrate && <div className="modal-backdrop"><div className="celebration"><div className="badge-medal">1st</div><p>FIRST RUN</p><h2>You did it!</h2><span>Your inaugural run is complete. The “First Run” badge is now yours.</span><button className="primary-button" type="button" onClick={() => setCelebrate(false)}>Add to my passport</button></div></div>}
    </main>
  )
}
