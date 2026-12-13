export async function api(path, options = {}) {
  const isForm = options.body instanceof FormData
  const response = await fetch(path, {
    ...options,
    credentials: 'same-origin',
    headers: options.body && !isForm ? { 'Content-Type': 'application/json' } : undefined,
  })
  const data = response.headers.get('Content-Type')?.includes('json')
    ? await response.json()
    : null

  if (!response.ok) {
    const error = new Error(data?.message || data?.detail || `Request failed (${response.status})`)
    error.status = response.status
    error.fields = data?.fieldErrors ?? {}
    throw error
  }
  return data
}