import { request } from './api'

export function isCoordinatorSessionError(error) {
  return error.status === 401 || error.status === 403
}

export function getPendingRecruiters() {
  return request('/api/auth/recruiters/pending')
}

export function approveRecruiter(userId) {
  return request(`/api/auth/recruiters/${userId}/approve`, {
    method: 'POST',
    body: JSON.stringify({}),
  })
}

export function getAcceptedOffers() {
  return request('/api/placements/accepted')
}

export function getConfirmedPlacements() {
  return request('/api/placements/confirmed')
}

export function confirmPlacement(applicationId) {
  return request(`/api/placements/${applicationId}/confirm`, { method: 'POST' })
}

export function getFollowUpQueue() {
  return request('/api/placements/follow-up')
}
