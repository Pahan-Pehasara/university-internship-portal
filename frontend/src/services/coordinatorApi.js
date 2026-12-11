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