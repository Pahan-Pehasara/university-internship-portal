export async function getPendingRecruiters() {
  const response = await fetch('/api/auth/recruiters/pending', {
    method: 'GET',
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new Error(`Unable to load pending recruiters (${response.status})`)
  }

  return response.json()
}

export async function loginCoordinator(email, password) {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    credentials: 'same-origin',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ email, password })
  })

  if (!response.ok) {
    throw new Error(`Login failed (${response.status})`)
  }

  return response.json()
}

export async function getCurrentUser() {
  const response = await fetch('/api/auth/me', {
    method: 'GET',
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new Error(`Unable to verify session (${response.status})`)
  }

  return response.json()
}

export async function approveRecruiter(userId) {
  const response = await fetch(`/api/auth/recruiters/${userId}/approve`, {
    method: 'POST',
    credentials: 'same-origin',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({})
  })

  if (!response.ok) {
    throw new Error(`Recruiter approval failed (${response.status})`)
  }

  return response.json()
}

export async function logoutCoordinator() {
  const response = await fetch('/api/auth/logout', {
    method: 'POST',
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new Error(`Logout failed (${response.status})`)
  }
}

export async function getAcceptedOffers() {
  const response = await fetch('/api/placements/accepted', {
    method: 'GET',
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new Error(`Unable to load accepted offers (${response.status})`)
  }

  return response.json()
}

export async function getConfirmedPlacements() {
  const response = await fetch('/api/placements/confirmed', {
    method: 'GET',
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new Error(`Unable to load confirmed placements (${response.status})`)
  }

  return response.json()
}

export async function confirmPlacement(applicationId) {
  const response = await fetch(`/api/placements/${applicationId}/confirm`, {
    method: 'POST',
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new Error(`Placement confirmation failed (${response.status})`)
  }

  return response.json()
}

export async function getFollowUpQueue() {
  const response = await fetch('/api/placements/follow-up', {
    method: 'GET',
    credentials: 'same-origin'
  })

  if (!response.ok) {
    throw new Error(`Unable to load follow-up queue (${response.status})`)
  }

  return response.json()
}