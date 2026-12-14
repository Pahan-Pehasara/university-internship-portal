import StatusBadge from '../../StatusBadge'
import { useEffect, useState } from 'react'
import { getPendingRecruiters, approveRecruiter, isCoordinatorSessionError } from '../../services/coordinatorApi'

export default function RecruiterApprovals({ onSessionExpired }) {
  const [recruiters, setRecruiters] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [approvingId, setApprovingId] = useState(null)
  const [refresh, setRefresh] = useState(0)

  useEffect(() => {
    let active = true

    async function loadRecruiters() {
      try {
        const data = await getPendingRecruiters()

        if (active) {
          setRecruiters(data)
        }
      } catch (err) {
        if (active) {
          if (isCoordinatorSessionError(err)) {
            onSessionExpired()
          } else {
            setError(err.message)
          }
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    loadRecruiters()

    return () => {
      active = false
    }
  }, [onSessionExpired, refresh])

  function retry() {
    setError('')
    setLoading(true)
    setRefresh(value => value + 1)
  }

  async function handleApprove(userId) {
    if (approvingId !== null) return

    setApprovingId(userId)
    setError('')
    setMessage('')

    try {
      const approvedRecruiter = await approveRecruiter(userId)

      setMessage(`${approvedRecruiter.email} approved successfully.`)

      setRecruiters(currentRecruiters =>
        currentRecruiters.filter(recruiter => recruiter.userId !== userId)
      )

      try {
        const updatedRecruiters = await getPendingRecruiters()
        setRecruiters(updatedRecruiters)
      } catch (err) {
        if (isCoordinatorSessionError(err)) {
          onSessionExpired()
        } else {
          setError(`Approval succeeded, but the list could not refresh: ${err.message}`)
        }
      }
    } catch (err) {
      if (isCoordinatorSessionError(err)) {
        onSessionExpired()
      } else {
        setError(err.message)
      }
    } finally {
      setApprovingId(null)
    }
  }

  return (
    <section id="recruiter-approvals" className="panel queue-card">
      <div className="section-heading">
        <h2>Recruiter approvals</h2>
        {!loading && !error && <span className="count">{recruiters.length} pending</span>}
      </div>

      <p>Review and approve pending recruiter accounts.</p>

      {loading && <p role="status">Loading pending recruiters…</p>}

      {error && (
        <p role="alert">
          {error}
          {' '}<button type="button" onClick={retry} disabled={approvingId !== null}>Retry</button>
        </p>
      )}

      {message && (
        <p className="feedback-success" role="status">
          {message}
        </p>
      )}

      {!loading && !error && recruiters.length === 0 && (
        <p>No pending recruiter accounts.</p>
      )}

      {!loading && recruiters.map(recruiter => (
        <div className="card" key={recruiter.userId}>
          <h3>{recruiter.email}</h3>

          <p>Recruiter ID: {recruiter.userId}</p>

          <p>Role: {recruiter.role}</p>

          <p>Status: <StatusBadge status={recruiter.recruiterApprovalStatus} /></p>

          <button
            disabled={approvingId !== null}
            onClick={() => handleApprove(recruiter.userId)}
          >
            {approvingId === recruiter.userId
              ? 'Approving...'
              : 'Approve Recruiter'}
          </button>
        </div>
      ))}
    </section>
  )
}
