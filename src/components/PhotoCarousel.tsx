import { ChevronLeft, ChevronRight } from 'lucide-react'
import { useState } from 'react'

export default function PhotoCarousel({ images, title, tone = 0 }: { images: string[]; title: string; tone?: number }) {
  const [index, setIndex] = useState(0)
  const safeImages = Array.isArray(images) ? images : []
  const move = (delta: number) => setIndex((current) => (current + delta + safeImages.length) % safeImages.length)
  return (
    <div className={`photo-carousel tone-${tone}`}>
      <div className="photo-fallback">
        <span>{title}</span>
        <small>PHOTO PLACEHOLDER</small>
      </div>
      {safeImages[index] && <img src={safeImages[index]} alt={`${title} photo ${index + 1}`} onError={(e) => { e.currentTarget.style.display = 'none' }} />}
      {safeImages.length > 1 && (
        <>
          <button className="carousel-arrow left" type="button" aria-label="Previous photo" onClick={() => move(-1)}><ChevronLeft size={16} /></button>
          <button className="carousel-arrow right" type="button" aria-label="Next photo" onClick={() => move(1)}><ChevronRight size={16} /></button>
          <div className="carousel-dots">
            {safeImages.map((_, dot) => <button key={dot} type="button" aria-label={`Photo ${dot + 1}`} className={dot === index ? 'dot active' : 'dot'} onClick={() => setIndex(dot)} />)}
          </div>
        </>
      )}
    </div>
  )
}
