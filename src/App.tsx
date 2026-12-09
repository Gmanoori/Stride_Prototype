import { useState } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { Toaster } from 'sonner'
import AppNav from './components/AppNav'
import OnboardingModal from './components/OnboardingModal'
import type { Passport } from './lib/types'
import Home from './routes/Home'
import Bookings from './routes/Bookings'
import Track from './routes/Track'
import Profile from './routes/Profile'

function readPassport(): Passport | null {
  try { return JSON.parse(localStorage.getItem('stride-passport-v2') || 'null') } catch { return null }
}

export default function App() {
  const [passport, setPassport] = useState<Passport | null>(() => readPassport())
  const [editing, setEditing] = useState(false)
  return (
    <BrowserRouter>
      <div className="app-shell">
        <Routes>
          <Route path="/" element={passport ? <Home passport={passport} /> : <Navigate to="/" replace />} />
          <Route path="/bookings" element={passport ? <Bookings /> : <Navigate to="/" replace />} />
          <Route path="/track" element={passport ? <Track /> : <Navigate to="/" replace />} />
          <Route path="/profile" element={passport ? <Profile passport={passport} onEdit={() => setEditing(true)} onUpdate={setPassport} /> : <Navigate to="/" replace />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
        {passport && <AppNav />}
      </div>
      <OnboardingModal open={!passport || editing} existing={passport} onSave={(value) => { setPassport(value); setEditing(false) }} />
      <Toaster position="top-center" />
    </BrowserRouter>
  )
}
