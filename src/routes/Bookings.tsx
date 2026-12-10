import { CalendarDays, Clock3, MapPin, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import { getClubs, getEvents } from '../lib/content'
import { cloud } from '../lib/cloud-client'
import { runnerToken } from '../lib/token'
import type { EventItem } from '../lib/types'
import { openExternalUrl } from '../lib/external-links'
import { toast } from 'sonner'

export default function Bookings() {
  const [ids, setIds] = useState<string[]>(() => JSON.parse(localStorage.getItem('stride-bookings-v2') || '[]'))
  const events = getEvents()
  const clubs = getClubs()
  useEffect(() => {
    if (!cloud) return
    cloud.from('bookings').select('event_id').eq('runner_token', runnerToken()).then(({ data }) => {
      if (data) setIds(data.map((row) => row.event_id))
    })
  }, [])
  const cancel = async (event: EventItem) => {
    if (!window.confirm(`Cancel your spot for ${event.title}?`)) return
    const next = ids.filter((id) => id !== event.id)
    setIds(next)
    localStorage.setItem('stride-bookings-v2', JSON.stringify(next))
    if (cloud) await cloud.from('bookings').delete().eq('runner_token', runnerToken()).eq('event_id', event.id)
  }
  const booked = events.filter((event) => ids.includes(event.id))
  return (
    <main className="screen"><header className="screen-header"><div><p className="eyebrow">Your schedule</p><h1>Bookings</h1></div></header>
      {booked.length ? <div className="booking-list">{booked.map((event) => <article className="booking-card" key={event.id}><div className="booking-date"><strong>{new Date(`${event.date}T00:00:00`).getDate()}</strong><span>{new Date(`${event.date}T00:00:00`).toLocaleDateString('en-IN', { month: 'short' })}</span></div><div className="booking-info"><p>{clubs.find((club) => club.id === event.club)?.name}</p><h3>{event.title}</h3><div className="booking-meta"><span><Clock3 size={15} />{event.time}</span><span><MapPin size={15} />{event.area}</span></div><div className="booking-actions"><button type="button" onClick={() => void openExternalUrl(event.whatsapp).catch(() => toast.error('Could not open the WhatsApp community link.'))}>Join WhatsApp Community</button><button className="cancel-button" type="button" onClick={() => cancel(event)}><X size={15} /> Cancel</button></div></div></article>)}</div> :
        <div className="empty-state"><CalendarDays size={36} /><h2>No runs booked yet</h2><p>Explore upcoming runs and save a spot.</p></div>}
    </main>
  )
}
