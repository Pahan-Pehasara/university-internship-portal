export async function request(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    credentials: 'same-origin',
    headers: options.body ? { 'Content-Type': 'application/json' } : undefined,
  })
  const data = response.headers.get('Content-Type')?.includes('json')
    ? await response.json()
    : null

  if (!response.ok) {
    const error = new Error(data?.message || data?.detail || 'Request failed (' + response.status + ')')
    error.status = response.status
    error.fields = data?.fieldErrors ?? {}
    throw error
  }
  if (data === null) throw new Error('The server did not return the expected data.')
  return data
}
