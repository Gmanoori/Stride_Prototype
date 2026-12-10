import { useEffect, useState } from 'react'
import { SlidersHorizontal } from 'lucide-react'
import EventCard from '../components/EventCard'
import PhotoCarousel from '../components/PhotoCarousel'
import { getClubs, getEvents, getPincodes } from '../lib/content'
import { haversineKm } from '../lib/utils'
import type { Passport, EventItem, ClubItem } from '../lib/types'
import { cloud } from '../lib/cloud-client'
import { runnerToken } from '../lib/token'
import { openExternalUrl } from '../lib/external-links'
import { toast } from 'sonner'

export default function Home({ passport }: { passport: Passport }) {
  const [tab, setTab] = useState<'near' | 'popular'>('near')
  const [compare, setCompare] = useState(false)
  const [bookings, setBookings] = useState<string[]>(() => JSON.parse(localStorage.getItem('stride-bookings-v2') || '[]'))
  const events = getEvents()
  const clubs = getClubs()
  const pincodes = getPincodes()

  useEffect(() => {
    if (!cloud) return
    cloud.from('bookings').select('event_id').eq('runner_token', runnerToken()).then(({ data }) => {
      if (data) setBookings(data.map((row) => row.event_id))
    })
  }, [])

  const nearby = events.filter((event) => {
    const origin = pincodes[passport.pincode]
    const target = pincodes[event.pincode]
    return origin && target ? haversineKm(origin[0], origin[1], target[0], target[1]) <= passport.radius_km : true
  })
  const visible = tab === 'popular' ? events.filter((event) => event.popular) : nearby

  const book = async (event: EventItem) => {
    if (!bookings.includes(event.id)) {
      const next = [...bookings, event.id]
      setBookings(next)
      localStorage.setItem('stride-bookings-v2', JSON.stringify(next))
      if (cloud) await cloud.from('bookings').upsert({ runner_token: runnerToken(), event_id: event.id }, { onConflict: 'runner_token,event_id' })
    }
    try {
      await openExternalUrl(event.whatsapp)
    } catch {
      toast.error('Could not open the WhatsApp community link.')
    }
  }

  return (
    <main className="screen home-screen">
      <header className="screen-header home-header">
        <div><p className="eyebrow">Good morning, {passport.full_name.split(' ')[0] || 'runner'}</p><h1>Find your next run</h1></div>
        <button className="location-pill" type="button" title="Your location"><span>{passport.pincode}</span><b>{passport.radius_km} km</b></button>
      </header>
      <button className={`compare-toggle ${compare ? 'active' : ''}`} type="button" onClick={() => setCompare((value) => !value)}><SlidersHorizontal size={16} /> Club Comparison</button>
      {compare ? (
        <section className="club-comparison">
          <div className="section-heading"><h2>Club strengths</h2><p>Positive traits, side by side</p></div>
          <div className="club-grid">{clubs.map((club, index) => <ClubCard key={club.id} club={club} index={index} />)}</div>
        </section>
      ) : (
        <>
          <div className="run-tabs"><button type="button" className={tab === 'near' ? 'active' : ''} onClick={() => setTab('near')}>Runs Near You</button><button type="button" className={tab === 'popular' ? 'active' : ''} onClick={() => setTab('popular')}>Popular</button></div>
          <section className="event-grid">{visible.map((event) => <EventCard key={event.id} event={event} clubName={clubs.find((club) => club.id === event.club)?.name || event.club} booked={bookings.includes(event.id)} onBook={book} />)}</section>
        </>
      )}
    </main>
  )
}

function ClubCard({ club, index }: { club: ClubItem; index: number }) {
  const share = async (channel: 'instagram' | 'strava' | 'whatsapp') => {
    if (cloud) await cloud.from('handle_shares').insert({ runner_token: runnerToken(), club_id: club.id, channel })
    const url = channel === 'instagram'
      ? `https://instagram.com/${club.handles.instagram}`
      : channel === 'strava'
        ? `https://www.strava.com/clubs/${club.handles.strava}`
        : club.handles.whatsapp
    await openExternalUrl(url)
  }
  const metrics = [['Strength', club.strength], ['Vibe', club.vibe], ['Cooldown', club.cooldown], ['Chemistry', club.chemistry], ['Access', club.access]] as const
  return (
    <article className="club-card">
      <PhotoCarousel images={club.images} title={club.name} tone={index + 1} />
      <div className="club-card-body"><p className="club-name">{club.tagline}</p><h3>{club.name}</h3><p>{club.description}</p>
        <div className="metric-list">{metrics.map(([label, value]) => <div key={label}><div><span>{label}</span><strong>{value.toFixed(1)}</strong></div><div className="metric-track"><span style={{ width: `${value * 20}%` }} /></div></div>)}</div>
        <div className="share-actions"><button type="button" onClick={() => void share('instagram').catch(() => toast.error('Could not open this club link.'))}>Instagram</button><button type="button" onClick={() => void share('strava').catch(() => toast.error('Could not open this club link.'))}>Strava</button><button type="button" onClick={() => void share('whatsapp').catch(() => toast.error('Could not open this club link.'))}>WhatsApp</button></div>
      </div>
    </article>
  )
}
