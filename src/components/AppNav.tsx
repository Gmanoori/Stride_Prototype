import { Bookmark, Compass, Activity, User } from 'lucide-react'
import { NavLink } from 'react-router-dom'

const items = [
  { to: '/', label: 'Home', icon: Compass },
  { to: '/bookings', label: 'Bookings', icon: Bookmark },
  { to: '/track', label: 'Track', icon: Activity },
  { to: '/profile', label: 'Passport', icon: User },
]

export default function AppNav() {
  return (
    <nav className="app-nav" aria-label="Main navigation">
      {items.map(({ to, label, icon: Icon }) => (
        <NavLink key={to} to={to} end={to === '/'} className={({ isActive }) => `nav-item${isActive ? ' active' : ''}`}>
          <Icon size={20} strokeWidth={2} />
          <span>{label}</span>
        </NavLink>
      ))}
    </nav>
  )
}
