async function request(path, failure, options) {
  const response = await fetch(path, { credentials: 'same-origin', ...options })

  if (!response.ok) {
    const body = response.headers.get('content-type')?.includes('json')
      ? await response.json().catch(() => null)
      : null
    const message = body?.detail || body?.message
    const error = new Error(message || `${failure} (${response.status})`)
    error.status = response.status
    throw error
  }

  if (response.status !== 204) {
    return response.json()
  }
}

export function isCoordinatorSessionError(error) {
  return error.status === 401 || error.status === 403
}

export function getPendingRecruiters() {
  return request('/api/auth/recruiters/pending', 'Unable to load pending recruiters')
}

export function loginCoordinator(email, password) {
  return request('/api/auth/login', 'Login failed', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  })
}

export function getCurrentUser() {
  return request('/api/auth/me', 'Unable to verify session')
}

export function approveRecruiter(userId) {
  return request(`/api/auth/recruiters/${userId}/approve`, 'Recruiter approval failed', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({})
  })
}

export function logoutCoordinator() {
  return request('/api/auth/logout', 'Logout failed', { method: 'POST' })
}

export function getAcceptedOffers() {
  return request('/api/placements/accepted', 'Unable to load accepted offers')
}

export function getConfirmedPlacements() {
  return request('/api/placements/confirmed', 'Unable to load confirmed placements')
}

export function confirmPlacement(applicationId) {
  return request(`/api/placements/${applicationId}/confirm`, 'Placement confirmation failed', {
    method: 'POST'
  })
}

export function getFollowUpQueue() {
  return request('/api/placements/follow-up', 'Unable to load follow-up queue')
}
