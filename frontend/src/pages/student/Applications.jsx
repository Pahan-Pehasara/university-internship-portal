import StatusBadge from '../../StatusBadge'
import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../services/api'

export default function Applications({ offersOnly = false }) {
  const { student, sessionExpired } = useOutletContext()
  const title = offersOnly ? 'My Offers' : 'My Applications'
  return (
    <>
      <h2>{title}</h2>
      {student
        ? <ApplicationList key={`${student.userId}-${offersOnly}`} offersOnly={offersOnly} sessionExpired={sessionExpired} />
        : <p>Sign in as a student to view {offersOnly ? 'offers' : 'applications'}.</p>}
    </>
  )
}

function ApplicationList({ offersOnly, sessionExpired }) {
  const [applications, setApplications] = useState(null)
  const [loadError, setLoadError] = useState('')
  const [refresh, setRefresh] = useState(0)
  const [respondingId, setRespondingId] = useState(null)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    request('/api/applications/me', { signal: controller.signal })
      .then(data => {
        if (!controller.signal.aborted) setApplications(data)
      })
      .catch(reason => {
        if (controller.signal.aborted) return
        if (reason.status === 401 || reason.status === 403) sessionExpired()
        else setLoadError(reason.message)
      })
    return () => controller.abort()
  }, [refresh, sessionExpired])

  function retry() {
    setApplications(null)
    setLoadError('')
    setRefresh(value => value + 1)
  }

  async function respond(applicationId, decision) {
    if (respondingId !== null) return
    setRespondingId(applicationId)
    setMessage('')
    setError('')
    try {
      const updated = await request(`/api/placements/offers/${applicationId}/response`, {
        method: 'PATCH',
        body: JSON.stringify({ decision }),
      })
      setApplications(current => current.map(application => application.id === updated.id
        ? { ...application, ...updated }
        : application))
      setMessage(decision === 'ACCEPT' ? 'Offer accepted.' : 'Offer declined.')
    } catch (reason) {
      if (reason.status === 401 || reason.status === 403) sessionExpired()
      else {
        setError(reason.message)
        if (reason.status === 409) retry()
      }
    } finally {
      setRespondingId(null)
    }
  }

  const visible = offersOnly ? applications?.filter(application => application.status === 'OFFERED') : applications
  return (
    <>
      {loadError && <p role="alert">{loadError} <button type="button" onClick={retry}>Retry</button></p>}
      {message && <p className="feedback-success" role="status">{message}</p>}
      {error && <p role="alert">{error}</p>}
      {!applications && !loadError && <p role="status">Loading applications…</p>}
      {visible?.length === 0 && <p>{offersOnly ? 'No pending offers.' : 'You have not applied for any vacancies yet.'}</p>}
      {visible?.map(application => (
        <article className="card" key={application.id}>
          <h3>Application #{application.id}</h3>
          <p>Vacancy #{application.vacancyId}</p>
          <p>Status <StatusBadge status={application.status} /></p>
          {application.createdAt && <p>Applied {new Date(application.createdAt).toLocaleString()}</p>}
          {offersOnly && (
            <div>
              <button type="button" disabled={respondingId !== null} onClick={() => respond(application.id, 'ACCEPT')}>Accept</button>
              <button type="button" disabled={respondingId !== null} onClick={() => respond(application.id, 'DECLINE')}>Decline</button>
            </div>
          )}
        </article>
      ))}
    </>
  )
}
