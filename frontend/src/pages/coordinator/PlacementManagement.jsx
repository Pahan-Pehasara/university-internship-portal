import { useCallback, useEffect, useRef, useState } from 'react'

import AcceptedOffers from './AcceptedOffers'
import ConfirmedPlacements from './ConfirmedPlacements'
import FollowUpQueue from './FollowUpQueue'

import {
  getAcceptedOffers,
  getConfirmedPlacements,
  getFollowUpQueue,
  confirmPlacement,
  isCoordinatorSessionError
} from '../../services/coordinatorApi'

export default function PlacementManagement({ onSessionExpired }) {
  const [offers, setOffers] = useState([])
  const [placements, setPlacements] = useState([])
  const [students, setStudents] = useState([])

  const [loading, setLoading] = useState(true)

  const [offersError, setOffersError] = useState('')
  const [placementsError, setPlacementsError] = useState('')
  const [followUpError, setFollowUpError] = useState('')

  const [confirmingId, setConfirmingId] = useState(null)
  const [message, setMessage] = useState('')
  const [confirmationError, setConfirmationError] = useState('')

  const requestId = useRef(0)

  const loadPlacementData = useCallback(() => {
    return Promise.allSettled([
      getAcceptedOffers(),
      getConfirmedPlacements(),
      getFollowUpQueue()
    ])
  }, [])

  const applyPlacementResults = useCallback((results) => {
    if (results.some(result => result.status === 'rejected' && isCoordinatorSessionError(result.reason))) {
      onSessionExpired()
      return
    }

    if (results[0].status === 'fulfilled') {
      setOffers(results[0].value)
    } else {
      setOffersError(results[0].reason.message)
    }

    if (results[1].status === 'fulfilled') {
      setPlacements(results[1].value)
    } else {
      setPlacementsError(results[1].reason.message)
    }

    if (results[2].status === 'fulfilled') {
      setStudents(results[2].value)
    } else {
      setFollowUpError(results[2].reason.message)
    }

    setLoading(false)
  }, [onSessionExpired])

  useEffect(() => {
    const currentRequest = ++requestId.current

    loadPlacementData().then((results) => {
      if (currentRequest === requestId.current) {
        applyPlacementResults(results)
      }
    })

    return () => {
      requestId.current += 1
    }
  }, [loadPlacementData, applyPlacementResults])

  async function refreshPlacementData() {
    const currentRequest = ++requestId.current

    setLoading(true)
    setOffersError('')
    setPlacementsError('')
    setFollowUpError('')

    const results = await loadPlacementData()

    if (currentRequest === requestId.current) {
      applyPlacementResults(results)
    }
  }
  async function handleConfirm(applicationId) {
    if (confirmingId !== null || loading) return

    setConfirmingId(applicationId)
    setMessage('')
    setConfirmationError('')

    try {
      await confirmPlacement(applicationId)

      setMessage(
        `Application #${applicationId} confirmed successfully.`
      )

      await refreshPlacementData()
    } catch (err) {
      if (isCoordinatorSessionError(err)) {
        onSessionExpired()
      } else {
        setConfirmationError(err.message)
      }
    } finally {
      setConfirmingId(null)
    }
  }

  function handleRefresh() {
    if (confirmingId === null && !loading) {
      refreshPlacementData()
    }
  }

  return (
    <section className="placement-management">
      {message && (
        <p className="feedback-success" role="status">
          {message}
        </p>
      )}

      {confirmationError && (
        <p role="alert">
          {confirmationError}
        </p>
      )}

      <div className="coordinator-grid">
        <AcceptedOffers
          offers={offers}
          loading={loading}
          error={offersError}
          confirmingId={confirmingId}
          onConfirm={handleConfirm}
          onRefresh={handleRefresh}
        />
        <FollowUpQueue
          students={students}
          loading={loading}
          error={followUpError}
          onRefresh={handleRefresh}
        />
        <ConfirmedPlacements
          placements={placements}
          loading={loading}
          error={placementsError}
          onRefresh={handleRefresh}
        />
      </div>
    </section>
  )
}
