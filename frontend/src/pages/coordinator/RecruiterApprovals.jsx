import { useEffect, useState } from 'react'
import { getPendingRecruiters, approveRecruiter } from '../../services/coordinatorApi'

export default function RecruiterApprovals() {
  const [recruiters, setRecruiters] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [approvingId, setApprovingId] = useState(null)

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
          setError(err.message)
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
  }, [])

    async function handleApprove(userId) {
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
        setError(`Approval succeeded, but the list could not refresh: ${err.message}`)
      }
    } catch (err) {
      setError(err.message)
    } finally {
      setApprovingId(null)
    }
  }

    return (
    <section className="recruiter-approvals">
      <h1>Recruiter Approvals</h1>

      <p>Review and approve pending recruiter accounts.</p>

      {loading && <p>Loading pending recruiters...</p>}

      {error && (
        <p className="approval-error" role="alert">
          {error}
        </p>
      )}

      {message && (
        <p className="approval-success" role="status">
          {message}
        </p>
      )}

      {!loading && !error && (
        <div className="card">
          <p>Pending Recruiters</p>
          <h2>{recruiters.length}</h2>
        </div>
      )}

      {!loading && !error && recruiters.length === 0 && (
        <p>No pending recruiter accounts.</p>
      )}

      {recruiters.map(recruiter => (
        <div className="card recruiter-card" key={recruiter.userId}>
          <h3>{recruiter.email}</h3>

          <p>Recruiter ID: {recruiter.userId}</p>

          <p>Role: {recruiter.role}</p>

          <p>Status: {recruiter.recruiterApprovalStatus}</p>

          <button
            className="approve-button"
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