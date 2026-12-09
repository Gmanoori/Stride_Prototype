import { CalendarDays, Clock3, MapPin, Sparkles } from 'lucide-react'
import type { EventItem } from '../lib/types'
import PhotoCarousel from './PhotoCarousel'

export default function EventCard({ event, clubName, booked, onBook }: {
  event: EventItem
  clubName: string
  booked: boolean
  onBook: (event: EventItem) => void
}) {
  const date = new Date(`${event.date}T${event.time}:00`)
  return (
    <article className="event-card">
      <PhotoCarousel images={event.images} title={event.title} tone={event.inaugural ? 1 : event.popular ? 2 : 3} />
      <div className="event-content">
        <div className="badge-row">
          {event.inaugural && <span className="badge inaugural"><Sparkles size={12} /> FIRST RUN WELCOME</span>}
          {event.popular && <span className="badge popular">POPULAR</span>}
          {booked && <span className="badge booked">BOOKED</span>}
        </div>
        <p className="club-name">{clubName}</p>
        <h3>{event.title}</h3>
        <p className="event-description">{event.description}</p>
        <div className="event-meta">
          <span><CalendarDays size={15} /> {date.toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })}</span>
          <span><Clock3 size={15} /> {event.time}</span>
          <span><MapPin size={15} /> {event.area}</span>
        </div>
        <div className="event-stats">
          <div><strong>{event.distance_km} km</strong><span>Distance</span></div>
          <div><strong>{event.pace} /km</strong><span>Pace</span></div>
          <div><strong>{event.spots}</strong><span>Spots</span></div>
        </div>
        <div className="after-run"><span>After the run</span><strong>{event.post_run}</strong></div>
        <button className="primary-button" type="button" onClick={() => onBook(event)}>
          {booked ? 'Booked · Join WhatsApp' : 'Book Spot'}
        </button>
      </div>
    </article>
  )
}
