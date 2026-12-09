import { createClient } from '@supabase/supabase-js'
import { runnerToken } from './token'

const url = import.meta.env.VITE_SUPABASE_URL as string | undefined
const key = (import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY ||
  import.meta.env.VITE_SUPABASE_ANON_KEY) as string | undefined

export const cloud = url && key
  ? createClient(url, key, {
      global: { headers: { 'x-runner-token': runnerToken() } },
    })
  : null
