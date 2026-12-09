export type RunApp = { id: string; name: string; scheme: string; playStore: string }

export const RUN_APPS: RunApp[] = [
  { id: 'strava', name: 'Strava', scheme: 'strava://', playStore: 'https://play.google.com/store/apps/details?id=com.strava' },
  { id: 'adidas', name: 'Adidas Running', scheme: 'runtastic://', playStore: 'https://play.google.com/store/apps/details?id=com.runtastic.android' },
  { id: 'samsung', name: 'Samsung Health', scheme: 'samsunghealth://', playStore: 'https://play.google.com/store/apps/details?id=com.sec.android.app.shealth' },
]

export function openRunApp(app: RunApp): void {
  const start = Date.now()
  window.location.href = app.scheme
  window.setTimeout(() => {
    if (document.visibilityState === 'visible' && Date.now() - start < 1500) {
      window.open(app.playStore, '_blank', 'noopener,noreferrer')
    }
  }, 900)
}
