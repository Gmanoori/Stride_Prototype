import type { ClubItem, EventItem } from './types'

const eventFiles = import.meta.glob('../../content/events/*.md', { eager: true, query: '?raw', import: 'default' })
const clubFiles = import.meta.glob('../../content/clubs/*.md', { eager: true, query: '?raw', import: 'default' })
const pincodeFile = import.meta.glob('../../content/pincodes.md', { eager: true, query: '?raw', import: 'default' }) as Record<string, string>

function parseFrontmatter(raw: string): Record<string, unknown> {
  const normalized = raw.replace(/\r\n/g, '\n')
  const match = normalized.match(/^---\n([\s\S]*?)\n---/)
  if (!match) return {}
  const result: Record<string, unknown> = {}
  let key = ''
  let inArray = false
  let array: unknown[] = []
  let handles: Record<string, string> | null = null
  for (const line of match[1].split('\n')) {
    if (line.startsWith('  ') && line.includes(':') && handles) {
      const [handleKey, ...handleValue] = line.trim().split(':')
      handles[handleKey] = handleValue.join(':').trim()
      continue
    }
    if (line.startsWith('  - ')) {
      if (!inArray) inArray = true
      array.push(line.slice(4).trim())
      continue
    }
    if (inArray) {
      result[key] = array
      inArray = false
      array = []
    }
    const split = line.indexOf(':')
    if (split < 0) continue
    key = line.slice(0, split).trim()
    let value: unknown = line.slice(split + 1).trim()
    if (key === 'handles') {
      handles = {}
      result[key] = handles
      continue
    }
    handles = null
    if (typeof value === 'string') {
      if (/^["'].+["']$/.test(value)) value = value.slice(1, -1)
      else if (value === 'true') value = true
      else if (value === 'false') value = false
      else if (/^-?\d+(?:\.\d+)?$/.test(value)) value = Number(value)
    }
    if (key === 'handles') continue
    result[key] = value
  }
  if (inArray) result[key] = array
  return result
}

function parseMarkdown(raw: string) {
  const fm = parseFrontmatter(raw)
  const normalized = raw.replace(/\r\n/g, '\n')
  const end = normalized.indexOf('\n---\n')
  const description = end >= 0 ? normalized.slice(end + 5).trim() : ''
  return { fm, description }
}

export function getEvents(): EventItem[] {
  return Object.values(eventFiles).map((raw) => {
    const { fm, description } = parseMarkdown(raw as string)
    const event = { ...(fm as object), description } as EventItem
    event.images = Array.isArray(event.images) ? event.images : []
    return event
  })
}

export function getClubs(): ClubItem[] {
  return Object.values(clubFiles).map((raw) => {
    const { fm, description } = parseMarkdown(raw as string)
    const data = fm as unknown as ClubItem
    data.handles = data.handles || { instagram: '', strava: '', whatsapp: 'https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER' }
    data.images = Array.isArray(data.images) ? data.images : []
    return { ...data, description }
  })
}

export function getPincodes(): Record<string, [number, number]> {
  const raw = (Object.values(pincodeFile)[0] || '').replace(/\r\n/g, '\n')
  const block = raw.match(/---\n([\s\S]*?)\n---/)?.[1] || ''
  const result: Record<string, [number, number]> = {}
  for (const line of block.split('\n')) {
    const [key, value] = line.split(':').map((part) => part.trim())
    if (!key || !value) continue
    const [lat, lng] = value.split(',').map((part) => Number(part.trim()))
    result[key] = [lat, lng]
  }
  return result
}
