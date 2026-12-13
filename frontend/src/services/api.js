export async function request(path, { raw = false, ...options } = {}) {
  const headers = new Headers(options.headers)
  if (typeof options.body === 'string' && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }
  const response = await fetch(path, { ...options, headers, credentials: 'same-origin' })
  if (response.ok && raw) return response
  if (response.status === 204) return null

  const data = response.headers.get('Content-Type')?.includes('json')
    ? await response.json().catch(() => null)
    : null

  if (!response.ok) {
    const error = new Error(data?.message || data?.detail || data?.error || `Request failed (${response.status})`)
    error.status = response.status
    error.fields = data?.fieldErrors ?? {}
    throw error
  }
  if (data === null) throw new Error('The server did not return the expected data.')
  return data
}
