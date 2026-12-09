const TOKEN_KEY = 'stride-runner-token'

export function runnerToken(): string {
  if (typeof window === 'undefined') return 'server-render-token'
  let token = window.localStorage.getItem(TOKEN_KEY)
  if (!token) {
    token = crypto.randomUUID()
    window.localStorage.setItem(TOKEN_KEY, token)
  }
  return token
}
