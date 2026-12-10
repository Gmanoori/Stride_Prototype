import { AppLauncher } from '@capacitor/app-launcher'
import { Capacitor } from '@capacitor/core'
import { openExternalUrl } from './external-links'

export type RunApp = { id: string; name: string; scheme: string; playStore: string }

export const RUN_APPS: RunApp[] = [
  { id: 'strava', name: 'Strava', scheme: 'strava://', playStore: 'https://play.google.com/store/apps/details?id=com.strava' },
  { id: 'adidas', name: 'Adidas Running', scheme: 'runtastic://', playStore: 'https://play.google.com/store/apps/details?id=com.runtastic.android' },
  { id: 'samsung', name: 'Samsung Health', scheme: 'samsunghealth://', playStore: 'https://play.google.com/store/apps/details?id=com.sec.android.app.shealth' },
]

export async function openRunApp(app: RunApp): Promise<void> {
  if (Capacitor.isNativePlatform()) {
    try {
      await AppLauncher.openUrl({ url: app.scheme })
    } catch {
      const storeUrl = Capacitor.getPlatform() === 'ios'
        ? `https://apps.apple.com/search?term=${encodeURIComponent(app.name)}`
        : app.playStore
      await openExternalUrl(storeUrl)
    }
    return
  }

  const start = Date.now()
  window.location.href = app.scheme
  window.setTimeout(() => {
    if (document.visibilityState === 'visible' && Date.now() - start < 1500) {
      void openExternalUrl(app.playStore)
    }
  }, 900)
}
